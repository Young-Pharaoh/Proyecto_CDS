package controlador;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.dao.ProductoDAO;
import modelo.dao.PedidoDAO;
import modelo.entidad.DetallePedido;
import modelo.entidad.Pedido;
import modelo.entidad.Producto;
import modelo.entidad.Usuario;
import recursos.Carrito;
import recursos.ItemCarrito;

/**
 * CompraController — Purchase checkout pipeline (HU10, HU11, HU12, HU13).
 *
 * HU13: After a successful purchase, decrement stock by the purchased
 * quantity for each cart item (rejected if stock is insufficient).
 */
@WebServlet("/CompraController")
public class CompraController extends HttpServlet {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		this.ruteador(req, resp);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		this.ruteador(req, resp);
	}

	private void ruteador(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		String ruta = req.getParameter("ruta") == null ? "solicitarResumen" : req.getParameter("ruta");

		switch (ruta) {
		case "finalizarCompra":
			this.finalizarCompra(req, resp);
			break;
		case "solicitarResumen":
			this.solicitarResumen(req, resp);
			break;
		default:
			resp.sendRedirect("CarritoController?ruta=verCarrito");
			break;
		}
	}

	private void finalizarCompra(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		Carrito carrito = Carrito.getInstance();

		// 1. Empty cart guard
		if (carrito.estaVacio()) {
			req.setAttribute("error", "El carrito está vacío");
			resp.sendRedirect("CarritoController?ruta=verCarrito");
			return;
		}

		// 2. Session user guard
		Usuario usuario = (Usuario) req.getSession().getAttribute("usuario");
		if (usuario == null) {
			resp.sendRedirect("loginController?accion=solicitar");
			return;
		}

		// 3. Validate stock against current DB values before creating the order
		ProductoDAO productoDAO = ProductoDAO.getProductoDAO();
		for (ItemCarrito item : carrito.getItems()) {
			Producto actual = productoDAO.obtenerDetalles(item.getProducto().getIdProducto());
			if (actual == null || actual.getStock() < item.getCantidad()) {
				req.setAttribute("error", "Stock insuficiente para: "
						+ (actual != null ? actual.getNombre() : item.getProducto().getNombre()));
				req.getRequestDispatcher("jsp/mensajeerror.jsp").forward(req, resp);
				return;
			}
		}

		// 4. Build Pedido
		Pedido pedido = new Pedido();
		pedido.setCliente(usuario);
		pedido.setTotal(carrito.getTotal());

		// 5. Build DetallePedido for each cart item
		for (ItemCarrito item : carrito.getItems()) {
			DetallePedido detalle = new DetallePedido();
			detalle.setProducto(item.getProducto());
			detalle.setCantidad(item.getCantidad());
			detalle.setPrecioCompra(item.getProducto().getPrecio());
			pedido.agregarDetalle(detalle);
		}

		// 6. Persist Pedido
		PedidoDAO pedidoDAO = PedidoDAO.getPedidoDAO();
		boolean creado = pedidoDAO.crearPedido(pedido);
		if (!creado) {
			req.setAttribute("error", "Error al procesar la compra");
			req.getRequestDispatcher("jsp/mensajeerror.jsp").forward(req, resp);
			return;
		}

		// 7. HU13 — decrement stock from DB (keeps catalog and admin caches in sync)
		for (ItemCarrito item : carrito.getItems()) {
			boolean actualizado = productoDAO.actualizarInventario(item.getProducto(), item.getCantidad());
			if (!actualizado) {
				req.setAttribute("error", "Error al actualizar el inventario");
				req.getRequestDispatcher("jsp/mensajeerror.jsp").forward(req, resp);
				return;
			}
		}

		// 8. HU12 — clear cart after successful purchase
		Carrito.getInstance().vaciar();

		// 9–10. Receipt attributes
		req.setAttribute("pedido", pedido);
		String fechaCompra = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
		req.setAttribute("fechaCompra", fechaCompra);

		// 11. Forward to receipt view (HU11)
		req.getRequestDispatcher("jsp/resumencompra.jsp").forward(req, resp);
	}

	private void solicitarResumen(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String pedidoIdParam = req.getParameter("pedidoId");
		if (pedidoIdParam == null || pedidoIdParam.isBlank()) {
			resp.sendRedirect("CarritoController?ruta=verCarrito");
			return;
		}

		Long pedidoId = Long.parseLong(pedidoIdParam);
		Pedido pedido = PedidoDAO.getPedidoDAO().leerPedido(pedidoId);
		req.setAttribute("pedido", pedido);

		if (req.getAttribute("fechaCompra") == null) {
			String fechaCompra = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
			req.setAttribute("fechaCompra", fechaCompra);
		}

		req.getRequestDispatcher("jsp/resumencompra.jsp").forward(req, resp);
	}
}
