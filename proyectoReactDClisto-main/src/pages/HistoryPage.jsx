
import MainLayout from '../layouts/MainLayout';
import RemoteStatus from '../components/RemoteStatus';
import { useRemote } from '../data/useRemote';
import { getStoredOrders, session } from '../data/data';
import { Navigate } from 'react-router-dom';

function History() {
  const state = useRemote(getStoredOrders);

  const orders = state.data.filter(
    o => o.correo === session()?.correo
  );

  return (
    <MainLayout>
      <h2>Mis compras</h2>

      <RemoteStatus states={[state]} />

      {!state.loading && !state.error && orders.length === 0 && (
        <p>No tienes compras registradas.</p>
      )}

      {orders.map(o => (
        <div className="card p-3 mb-3" key={o.id}>
          <h5>
            Boleta #{o.id} — {o.estado}
          </h5>

          <p>
            {o.fecha} · ${o.total.toLocaleString('es-CL')}
          </p>

          {(o.detalles || []).map(d => (
            <div key={d.id}>
              {d.nombreProducto} × {d.cantidad} — $
              {d.subtotal.toLocaleString('es-CL')}
            </div>
          ))}

          <hr />

          <h6 className="fw-bold">
            Dirección de envío
          </h6>

          {o.calleEnvio ? (
            <>
              <div>
                {o.calleEnvio} {o.numeroEnvio}
              </div>

              <div>
                Comuna: {o.comunaEnvio}
              </div>

              <div>
                Región: {o.regionEnvio}
              </div>
            </>
          ) : (
            <p className="text-muted mb-0">
              Dirección de envío no registrada.
            </p>
          )}
        </div>
      ))}
    </MainLayout>
  );
}

export default function HistoryPage() {
  return session()
    ? <History />
    : <Navigate to="/login" replace />;
}
