
import { useRemote } from '../data/useRemote';
import RemoteStatus from '../components/RemoteStatus';
import React, { useContext, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import MainLayout from '../layouts/MainLayout';
import Button from '../components/Button';
import Badge from '../components/Badge';
import { CartContext } from '../context/CartContext';
import { getStoredProducts } from '../data/data';

const ProductDetailPage = () => {
  const { id } = useParams();
  const { addToCart } = useContext(CartContext);
  const productsState = useRemote(getStoredProducts);
  const products = productsState.data;

  const product = products.find(p => p.id === Number(id));

  const [quantity, setQuantity] = useState(1);
  const [added, setAdded] = useState(false);
  const [seleccion, setSeleccion] = useState(null);

  if (!product) {
    return (
      <MainLayout>
        <RemoteStatus states={[productsState]} />

        {!productsState.loading && !productsState.error && (
          <div className="alert alert-danger text-center my-5">
            <h3>Producto no encontrado</h3>

            <Link to="/productos" className="btn btn-dark mt-3">
              Volver al catálogo
            </Link>
          </div>
        )}
      </MainLayout>
    );
  }

  const imagenes = product.imagenes?.length
    ? product.imagenes
    : [{ id: 0, url: product.imagen }];

  const imagenActual =
    imagenes.find(i => i.id === seleccion)?.url ||
    imagenes[0].url;

  const cantidad = Math.max(
    1,
    Math.min(quantity, product.stock)
  );

  const handleAdd = () => {
    if (product.stock <= 0) return;

    addToCart(product, cantidad);
    setAdded(true);
    setTimeout(() => setAdded(false), 3000);
  };

  return (
    <MainLayout>
      <RemoteStatus states={[productsState]} />

      <div className="row g-5 align-items-center">
        <div className="col-md-6 text-center">
          <img
            src={imagenActual}
            alt={product.nombre}
            className="img-fluid rounded shadow-sm"
            style={{
              width: '100%',
              height: '450px',
              objectFit: 'contain'
            }}
          />

          <div className="d-flex justify-content-center flex-wrap gap-3 mt-4">
            {imagenes.map((imagen, index) => (
              <button
                key={imagen.id}
                type="button"
                aria-label={`Ver imagen ${index + 1}`}
                aria-pressed={imagenActual === imagen.url}
                onClick={() => setSeleccion(imagen.id)}
                className={`btn p-1 rounded ${
                  imagenActual === imagen.url
                    ? 'border border-2 border-dark'
                    : 'border border-secondary-subtle'
                }`}
              >
                <img
                  src={imagen.url}
                  alt={`${product.nombre} - Imagen ${index + 1}`}
                  style={{
                    width: '85px',
                    height: '85px',
                    objectFit: 'contain'
                  }}
                />
              </button>
            ))}
          </div>

          <p className="text-muted small mt-3">
            {imagenes.length} {imagenes.length === 1
              ? 'imagen disponible'
              : 'imágenes disponibles'}
          </p>
        </div>

        <div className="col-md-6">
          {product.esOferta && (
            <Badge bg="danger" className="mb-2">
              OFERTA ESPECIAL
            </Badge>
          )}

          <h1 className="fw-bold mb-3">
            {product.nombre}
          </h1>

          <p className="text-muted mb-4">
            {product.descripcion}
          </p>

          <div className="mb-4">
            {product.esOferta ? (
              <span className="fw-bold fs-2 text-danger">
                ${product.precioOferta.toLocaleString('es-CL')}
              </span>
            ) : (
              <span className="fw-bold fs-2">
                ${product.precio.toLocaleString('es-CL')}
              </span>
            )}
          </div>

          <p className="small text-muted mb-3">
            📦 Stock disponible:{' '}

            <strong className={
              product.stock < 5
                ? 'text-danger'
                : 'text-success'
            }>
              {product.stock} unidades
            </strong>
          </p>

          <div className="d-flex align-items-center gap-3 mb-4">
            <div
              className="input-group"
              style={{ width: '130px' }}
            >
              <button
                className="btn btn-outline-secondary"
                disabled={cantidad <= 1 || product.stock <= 0}
                onClick={() => setQuantity(cantidad - 1)}
              >
                -
              </button>

              <span className="input-group-text bg-white">
                {product.stock > 0 ? cantidad : 0}
              </span>

              <button
                className="btn btn-outline-secondary"
                disabled={cantidad >= product.stock}
                onClick={() => setQuantity(cantidad + 1)}
              >
                +
              </button>
            </div>

            <Button
              variant="dark"
              className="btn-lg px-4"
              disabled={product.stock <= 0}
              onClick={handleAdd}
            >
              Añadir al Carrito 🛒
            </Button>
          </div>

          {added && (
            <div className="alert alert-success py-2">
              ¡Producto añadido con éxito al carrito!{' '}

              <Link
                to="/carrito"
                className="fw-bold alert-link"
              >
                Ver carrito
              </Link>
            </div>
          )}
        </div>
      </div>
    </MainLayout>
  );
};

export default ProductDetailPage;
