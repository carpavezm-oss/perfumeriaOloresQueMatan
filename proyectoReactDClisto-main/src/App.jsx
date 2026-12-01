
import React from 'react';
import {
  BrowserRouter as Router,
  Routes,
  Route,
  Navigate,
  Outlet
} from 'react-router-dom';
import { CartProvider } from './context/CartContext';

import HomePage from './pages/HomePage';
import ProductsPage from './pages/ProductsPage';
import ProductDetailPage from './pages/ProductDetailPage';
import CartPage from './pages/CartPage';
import CheckoutPage from './pages/CheckoutPage';
import OrderSuccessPage from './pages/OrderSuccessPage';
import OrderErrorPage from './pages/OrderErrorPage';
import CategoriesPage from './pages/CategoriesPage';
import OffersPage from './pages/OffersPage';
import BlogPage from './pages/BlogPage';
import BlogDetailPage from './pages/BlogDetailPage';
import ContactPage from './pages/ContactPage';
import UsPage from './pages/UsPage';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import HistoryPage from './pages/HistoryPage';

import AdminDashboardPage from './pages/AdminDashboardPage';
import AdminOrdersPage from './pages/AdminOrdersPage';
import AdminProductsPage from './pages/AdminProductsPage';
import AdminCategoriesPage from './pages/AdminCategoriesPage';
import AdminUsersPage from './pages/AdminUsersPage';
import AdminBlogPage from './pages/AdminBlogPage';

import { session } from './data/data';

function AdminGuard({ children, allowVendedor = false }) {
  const roles = session()?.roles || [];

  if (roles.includes('ROLE_ADMINISTRADOR')) {
    return children;
  }

  if (roles.includes('ROLE_VENDEDOR')) {
    return allowVendedor
      ? children
      : <Navigate to="/admin/productos" replace />;
  }

  return <Navigate to="/login" replace />;
}

function StoreGuard() {
  const roles = session()?.roles || [];

  if (
    roles.includes('ROLE_VENDEDOR') &&
    !roles.includes('ROLE_ADMINISTRADOR')
  ) {
    return <Navigate to="/admin/productos" replace />;
  }

  return <Outlet />;
}

function App() {
  return (
    <CartProvider>
      <Router>
        <Routes>
          <Route element={<StoreGuard />}>
            <Route path="/" element={<HomePage />} />
            <Route path="/productos" element={<ProductsPage />} />
            <Route path="/producto/:id" element={<ProductDetailPage />} />
            <Route path="/carrito" element={<CartPage />} />
            <Route path="/checkout" element={<CheckoutPage />} />
            <Route path="/order-success" element={<OrderSuccessPage />} />
            <Route path="/order-error" element={<OrderErrorPage />} />
            <Route path="/categorias" element={<CategoriesPage />} />
            <Route path="/ofertas" element={<OffersPage />} />
            <Route path="/blog" element={<BlogPage />} />
            <Route path="/blog/:id" element={<BlogDetailPage />} />
            <Route path="/contacto" element={<ContactPage />} />
            <Route path="/nosotros" element={<UsPage />} />
            <Route path="/historial" element={<HistoryPage />} />
            <Route path="/registro" element={<RegisterPage />} />
            <Route path="/login" element={<LoginPage />} />
          </Route>

          <Route
            path="/admin"
            element={
              <AdminGuard>
                <AdminDashboardPage />
              </AdminGuard>
            }
          />

          <Route
            path="/admin/ordenes"
            element={
              <AdminGuard allowVendedor>
                <AdminOrdersPage />
              </AdminGuard>
            }
          />

          <Route
            path="/admin/productos"
            element={
              <AdminGuard allowVendedor>
                <AdminProductsPage />
              </AdminGuard>
            }
          />

          <Route
            path="/admin/categorias"
            element={
              <AdminGuard>
                <AdminCategoriesPage />
              </AdminGuard>
            }
          />

          <Route
            path="/admin/usuarios"
            element={
              <AdminGuard>
                <AdminUsersPage />
              </AdminGuard>
            }
          />

          <Route
            path="/admin/blog"
            element={
              <AdminGuard>
                <AdminBlogPage />
              </AdminGuard>
            }
          />

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </Router>
    </CartProvider>
  );
}

export default App;
