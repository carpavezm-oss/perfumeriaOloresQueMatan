import React from 'react';
import { NavLink, Link, useNavigate } from 'react-router-dom';
import { session, logout } from '../data/data';

const AdminSidebar = () => {
  const navigate = useNavigate();
  const roles = session()?.roles || [];

  const esAdmin = roles.includes('ROLE_ADMINISTRADOR');

  const cerrarSesion = () => {
    logout();
    navigate('/login', { replace: true });
  };

  const opciones = [
    { ruta: '/admin', nombre: '📊 Dashboard', soloAdmin: true },
    { ruta: '/admin/ordenes', nombre: '🛒 Órdenes / Boletas', soloAdmin: false },
    { ruta: '/admin/productos', nombre: '📦 Productos', soloAdmin: false },
    { ruta: '/admin/categorias', nombre: '🏷️ Categorías', soloAdmin: true },
    { ruta: '/admin/usuarios', nombre: '👥 Usuarios', soloAdmin: true },
    { ruta: '/admin/blog', nombre: '📖 Blog', soloAdmin: true }
  ];

  return (
    <div
      className="d-flex flex-column p-3 bg-dark text-white min-vh-100"
      style={{ width: '260px' }}
    >
      <Link
        to={esAdmin ? '/admin' : '/admin/productos'}
        className="text-white text-decoration-none mb-4 text-center"
      >
        <h4 className="fw-bold mb-0">
          {esAdmin ? '⚙️ Dashboard' : '📋 Panel Vendedor'}
        </h4>

        <small className="text-white-50">
          Olores Que Matan
        </small>
      </Link>

      <hr />

      <ul className="nav nav-pills flex-column mb-auto gap-1">
        {opciones
          .filter(opcion => esAdmin || !opcion.soloAdmin)
          .map(opcion => (
            <li className="nav-item" key={opcion.ruta}>
              <NavLink
                to={opcion.ruta}
                end={opcion.ruta === '/admin'}
                className={({ isActive }) =>
                  `nav-link text-white ${isActive ? 'active bg-primary' : ''}`
                }
              >
                {opcion.nombre}
              </NavLink>
            </li>
          ))}
      </ul>

      <hr />

      <div className="d-grid gap-2">
        {esAdmin && (
          <Link to="/" className="btn btn-outline-light btn-sm">
            🏠 Volver a la Tienda
          </Link>
        )}

        <button
          className="btn btn-outline-danger btn-sm"
          onClick={cerrarSesion}
        >
          Cerrar sesión
        </button>
      </div>
    </div>
  );
};

export default AdminSidebar;