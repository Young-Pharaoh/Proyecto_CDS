<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Resumen de Compra</title>
<link rel="stylesheet" href="../css/styles.css" />
<style>
  .success-banner {
    background-color: #d4edda;
    color: #155724;
    border: 1px solid #c3e6cb;
    border-radius: 6px;
    padding: 16px 20px;
    margin: 24px 0;
    font-size: 1.15rem;
    font-weight: 600;
    text-align: center;
  }
  .receipt-table {
    width: 100%;
    border-collapse: collapse;
    margin: 16px 0;
  }
  .receipt-table th,
  .receipt-table td {
    border: 1px solid #ddd;
    padding: 10px 12px;
    text-align: left;
  }
  .receipt-table th {
    background-color: #f5f5f5;
  }
  .receipt-meta {
    margin-bottom: 12px;
  }
  .receipt-meta p {
    margin: 4px 0;
  }
  .receipt-total {
    font-size: 1.2rem;
    font-weight: 700;
    text-align: right;
    margin-top: 12px;
  }
  .receipt-actions {
    display: flex;
    gap: 12px;
    margin-top: 24px;
    flex-wrap: wrap;
  }
</style>
</head>
<body>
    <nav class="navbar" role="navigation">
      <div class="container">
        <a href="ExplorarCatalogoController?ruta=verListaProductos" class="navbar-brand">Casita musical TALF</a>
        <ul class="navbar-nav">
          <li><a href="ExplorarCatalogoController?ruta=verListaProductos">Productos</a></li>
          <li class="nav-cart">
            <a href="CarritoController?ruta=verCarrito">Carrito</a>
          </li>
          <li><a href="loginController?accion=solicitar">Cerrar sesión</a></li>
        </ul>
      </div>
    </nav>

    <main>
      <header class="page-header">
        <div class="container">
          <h1>Resumen de Compra</h1>
        </div>
      </header>

      <section class="container">
        <div class="success-banner">
          ✓ ¡Compra realizada exitosamente!
        </div>

        <div class="card">
          <div class="receipt-meta">
            <p><strong>Número de compra:</strong> ${pedido.id}</p>
            <p><strong>Fecha:</strong> ${fechaCompra}</p>
            <p><strong>Cliente:</strong> ${pedido.cliente.nombre} ${pedido.cliente.apellido}</p>
          </div>

          <table class="receipt-table">
            <thead>
              <tr>
                <th>Producto</th>
                <th>Cantidad</th>
                <th>Precio unitario</th>
                <th>Subtotal</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="detalle" items="${pedido.detalles}">
                <tr>
                  <td>${detalle.producto.nombre}</td>
                  <td>${detalle.cantidad}</td>
                  <td>
                    <fmt:formatNumber value="${detalle.precioCompra}" type="currency" currencySymbol="$" />
                  </td>
                  <td>
                    <fmt:formatNumber value="${detalle.subtotal}" type="currency" currencySymbol="$" />
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>

          <div class="receipt-total">
            Total pagado:
            <fmt:formatNumber value="${pedido.total}" type="currency" currencySymbol="$" />
          </div>
        </div>

        <div class="receipt-actions">
          <a href="ExplorarCatalogoController?ruta=verListaProductos" class="btn btn-primary">Seguir comprando</a>
          <a href="loginController?accion=solicitar" class="btn btn-secondary">Ir al inicio</a>
        </div>
      </section>
    </main>
</body>
</html>
