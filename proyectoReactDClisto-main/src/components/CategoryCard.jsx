
import React, { useState } from 'react';
import { Link } from 'react-router-dom';

const CategoryCard = ({ category }) => {
  const [imagenFallida, setImagenFallida] = useState(null);

  const mostrarImagen =
    category.imagen &&
    imagenFallida !== category.imagen;

  return (
    <div
      className="card text-white bg-dark overflow-hidden shadow-sm h-100 border-0"
      style={{ minHeight: '200px' }}
    >
      {mostrarImagen && (
        <img
          src={category.imagen}
          className="card-img"
          alt={category.nombre}
          onError={() => setImagenFallida(category.imagen)}
          style={{
            height: '200px',
            objectFit: 'cover',
            filter: 'brightness(0.55)'
          }}
        />
      )}

      <div className="card-img-overlay d-flex flex-column justify-content-end p-3">
        <h4 className="card-title fw-bold mb-1 text-white">
          {category.nombre}
        </h4>

        <p className="card-text small mb-2 text-white">
          {category.descripcion}
        </p>

        <Link
          to={`/productos?cat=${category.slug}`}
          className="btn btn-sm btn-light w-100 fw-bold"
        >
          Ver Más
        </Link>
      </div>
    </div>
  );
};

export default CategoryCard;
