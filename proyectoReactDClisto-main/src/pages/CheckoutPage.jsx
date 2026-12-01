
import React, { useContext, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import MainLayout from '../layouts/MainLayout';
import RemoteStatus from '../components/RemoteStatus';
import { CartContext } from '../context/CartContext';
import { useRemote } from '../data/useRemote';
import {
  addOrder,
  session,
  request,
  collection,
  api
} from '../data/data';

const cargarRegiones = async () =>
  collection(await request(api.products, '/regiones'));

const cargarComunas = async () =>
  collection(await request(api.products, '/comunas'));

const CheckoutPage = () => {
  const { cart, cartTotal, clearCart } = useContext(CartContext);
  const navigate = useNavigate();

  const regiones = useRemote(cargarRegiones);
  const comunas = useRemote(cargarComunas);

  const [calle, setCalle] = useState('');
  const [numero, setNumero] = useState('');
  const [regionId, setRegionId] = useState('');
  const [comunaId, setComunaId] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const comunasDisponibles = comunas.data.filter(c =>
    String(c.region?.id) === regionId
  );

  const handleSubmit = async e => {
    e.preventDefault();

    const usuario = session();

    if (!usuario) {
      navigate('/login');
      return;
    }

    if (!cart.length || busy) return;

    setError('');

    if (!calle.trim() || !numero.trim() ||
        !regionId || !comunaId) {
      setError('Completa todos los datos de envio.');
      return;
    }

    if (!comunasDisponibles.some(c => String(c.id) === comunaId)) {
      setError('Selecciona una comuna valida.');
      return;
    }

    setBusy(true);

    try {
      const productos = cart.map(i => ({
        productoId: i.id,
        cantidad: i.cantidad
      }));

      const key = 'oqm_pending_' + usuario.correo;

      const previous = JSON.parse(
        localStorage.getItem(key) || 'null'
      );

      const envio = {
        calle: calle.trim(),
        numero: numero.trim(),
        comunaId: Number(comunaId)
      };

      if (previous && (
        JSON.stringify(previous.productos) !== JSON.stringify(productos) ||
        previous.calle !== envio.calle ||
        previous.numero !== envio.numero ||
        previous.comunaId !== envio.comunaId
      )) {
        throw Error(
          'Existe una compra pendiente. Recupera el carrito y la direccion originales.'
        );
      }

      const body = previous || {
        referencia: crypto.randomUUID(),
        productos,
        ...envio
      };

      localStorage.setItem(key, JSON.stringify(body));

      const result = await addOrder(body);

      if (result.estado !== 'CONFIRMADA') {
        throw Error('Compra pendiente. Reintenta con los mismos datos.');
      }

      localStorage.removeItem(key);

      clearCart();

      navigate('/order-success');

    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <MainLayout>
      <h2 className="fw-bold mb-4">
        Finalizar Compra
      </h2>

      <RemoteStatus states={[regiones, comunas]} />

      <div className="row g-5">
        <div className="col-md-7">
          <form
            onSubmit={handleSubmit}
            className="card p-4 shadow-sm border-0"
          >
            <h4 className="fw-bold mb-3">
              Dirección de envío
            </h4>

            <p className="text-muted">
              Ingresa la dirección donde deseas recibir tu pedido.
            </p>

            {error && (
              <div className="alert alert-danger">
                {error}
              </div>
            )}

            <div className="row g-3 mb-4">
              <div className="col-md-8">
                <label className="form-label">Calle</label>

                <input
                  className="form-control"
                  value={calle}
                  maxLength={150}
                  disabled={busy}
                  onChange={e => setCalle(e.target.value)}
                  required
                />
              </div>

              <div className="col-md-4">
                <label className="form-label">Número</label>

                <input
                  className="form-control"
                  value={numero}
                  maxLength={20}
                  disabled={busy}
                  onChange={e => setNumero(e.target.value)}
                  required
                />
              </div>

              <div className="col-md-6">
                <label className="form-label">Región</label>

                <select
                  className="form-select"
                  value={regionId}
                  disabled={busy || regiones.loading}
                  onChange={e => {
                    setRegionId(e.target.value);
                    setComunaId('');
                  }}
                  required
                >
                  <option value="">
                    Selecciona una región
                  </option>

                  {regiones.data.map(r => (
                    <option key={r.id} value={r.id}>
                      {r.nombre}
                    </option>
                  ))}
                </select>
              </div>

              <div className="col-md-6">
                <label className="form-label">Comuna</label>

                <select
                  className="form-select"
                  value={comunaId}
                  disabled={!regionId || busy || comunas.loading}
                  onChange={e => setComunaId(e.target.value)}
                  required
                >
                  <option value="">
                    Selecciona una comuna
                  </option>

                  {comunasDisponibles.map(c => (
                    <option key={c.id} value={c.id}>
                      {c.nombre}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            <p className="small text-muted">
              Compra de demostración, sin cobro ni despacho real.
            </p>

            <button
              type="submit"
              className="btn btn-primary btn-lg w-100"
              disabled={
                busy ||
                !cart.length ||
                regiones.loading ||
                comunas.loading
              }
            >
              {busy ? 'Procesando...' : 'Confirmar compra'}
            </button>
          </form>
        </div>

        <div className="col-md-5">
          <div className="card shadow-sm border-0 p-4 bg-light">
            <h4 className="fw-bold mb-3">
              Resumen de tu Pedido
            </h4>

            <ul className="list-group list-group-flush mb-3">
              {cart.map(item => (
                <li
                  key={item.id}
                  className="list-group-item d-flex justify-content-between align-items-center bg-transparent"
                >
                  <div>
                    <h6 className="my-0">{item.nombre}</h6>

                    <small className="text-muted">
                      Cant: {item.cantidad}
                    </small>
                  </div>

                  <span>
                    ${(item.precioFinal * item.cantidad)
                      .toLocaleString('es-CL')}
                  </span>
                </li>
              ))}
            </ul>

            <hr />

            <div className="d-flex justify-content-between fw-bold fs-5">
              <span>Total a Pagar:</span>

              <span className="text-primary">
                ${cartTotal.toLocaleString('es-CL')}
              </span>
            </div>
          </div>
        </div>
      </div>
    </MainLayout>
  );
};

export default CheckoutPage;
