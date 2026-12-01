
import React, { useState } from 'react';
import { useRemote } from '../data/useRemote';
import RemoteStatus from '../components/RemoteStatus';
import AdminLayout from '../layouts/AdminLayout';
import Button from '../components/Button';
import {
  getStoredOrders,
  request,
  api,
  session
} from '../data/data';

const AdminOrdersPage = () => {
  const ordersState = useRemote(getStoredOrders);
  const { data: orders } = ordersState;

  const roles = session()?.roles || [];
  const esAdmin = roles.includes('ROLE_ADMINISTRADOR');

  const [detalle, setDetalle] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const verDetalle = async id => {
    setError('');
    setDetalle(null);
    setLoading(true);

    try {
      const orden = await request(
        api.sales,
        `/boletas/${id}`,
        { auth: true }
      );

      setDetalle(orden);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  };

  const formatoPrecio = valor =>
    Number(valor || 0).toLocaleString('es-CL');

  return (
    <AdminLayout>
      <RemoteStatus states={[ordersState]} />

      <h2 className="fw-bold mb-4">
        {esAdmin
          ? '🛒 Gestión de Órdenes y Boletas'
          : '🛒 Listado de Órdenes y Boletas'}
      </h2>

      {error && (
        <div className="alert alert-danger">
          {error}
        </div>
      )}

      <div className="card shadow-sm border-0 p-3">
        <div className="table-responsive">
          <table className="table align-middle">
            <thead>
              <tr>
                <th>ID Orden</th>
                <th>Cliente</th>
                <th>Correo</th>
                <th>Total</th>
                <th>Fecha</th>
                <th>Estado</th>
                <th>Acción</th>
              </tr>
            </thead>

            <tbody>
              {orders.map(o => (
                <tr key={o.id}>
                  <td className="fw-bold">{o.id}</td>
                  <td>{o.cliente}</td>
                  <td>{o.correo}</td>

                  <td className="fw-bold">
                    ${formatoPrecio(o.total)}
                  </td>

                  <td>{o.fecha}</td>

                  <td>
                    <span className={`badge ${
                      o.estado === 'CONFIRMADA'
                        ? 'bg-success'
                        : 'bg-warning text-dark'
                    }`}>
                      {o.estado}
                    </span>
                  </td>

                  <td>
                    <Button
                      variant="outline-dark"
                      className="btn-sm"
                      disabled={loading}
                      onClick={() => verDetalle(o.id)}
                    >
                      Ver detalle
                    </Button>
                  </td>
                </tr>
              ))}

              {!ordersState.loading && orders.length === 0 && (
                <tr>
                  <td colSpan="7" className="text-center py-4">
                    No hay órdenes registradas.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {loading && (
        <div className="text-center py-4">
          Cargando detalle de la orden...
        </div>
      )}

      {detalle && (
        <div className="card shadow-sm border-0 p-4 mt-4">
          <div className="d-flex justify-content-between align-items-center mb-4">
            <h4 className="fw-bold mb-0">
              Detalle de orden #{detalle.id}
            </h4>

            <Button
              variant="outline-dark"
              onClick={() => setDetalle(null)}
            >
              Cerrar
            </Button>
          </div>

          <div className="row mb-4">
            <div className="col-md-6">
              <p>
                <strong>Referencia:</strong> {detalle.referencia}
              </p>

              <p>
                <strong>ID Cliente:</strong> {detalle.usuarioId}
              </p>

              <p>
                <strong>Correo:</strong> {detalle.correo}
              </p>
            </div>

            <div className="col-md-6">
              <p>
                <strong>Fecha:</strong>{' '}
                {new Date(detalle.fecha).toLocaleString('es-CL')}
              </p>

              <p>
                <strong>Estado:</strong> {detalle.estado}
              </p>
            </div>
          </div>

          <div className="border rounded bg-light p-3 mb-4">
            <h5 className="fw-bold mb-3">
              📍 Dirección de envío
            </h5>

            {detalle.calleEnvio ? (
              <div className="row">
                <div className="col-md-6">
                  <p>
                    <strong>Calle:</strong> {detalle.calleEnvio}
                  </p>

                  <p className="mb-md-0">
                    <strong>Número:</strong> {detalle.numeroEnvio}
                  </p>
                </div>

                <div className="col-md-6">
                  <p>
                    <strong>Comuna:</strong> {detalle.comunaEnvio}
                  </p>

                  <p className="mb-0">
                    <strong>Región:</strong> {detalle.regionEnvio}
                  </p>
                </div>
              </div>
            ) : (
              <p className="text-muted mb-0">
                Dirección de envío no registrada.
              </p>
            )}
          </div>

          <h5 className="fw-bold mb-3">
            Productos de la orden
          </h5>

          <div className="table-responsive">
            <table className="table align-middle">
              <thead>
                <tr>
                  <th>ID Producto</th>
                  <th>Producto</th>
                  <th>Cantidad</th>
                  <th>Precio unitario</th>
                  <th>Subtotal</th>
                </tr>
              </thead>

              <tbody>
                {(detalle.detalles || []).map(d => (
                  <tr key={d.id}>
                    <td>{d.productoId}</td>
                    <td>{d.nombreProducto}</td>
                    <td>{d.cantidad}</td>
                    <td>${formatoPrecio(d.precioUnitario)}</td>
                    <td>${formatoPrecio(d.subtotal)}</td>
                  </tr>
                ))}
              </tbody>

              <tfoot>
                <tr>
                  <td colSpan="4" className="text-end fw-bold">
                    Total
                  </td>

                  <td className="fw-bold">
                    ${formatoPrecio(detalle.total)}
                  </td>
                </tr>
              </tfoot>
            </table>
          </div>
        </div>
      )}
    </AdminLayout>
  );
};

export default AdminOrdersPage;
