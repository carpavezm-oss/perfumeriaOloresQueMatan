import { useRemote } from '../data/useRemote';
import RemoteStatus from '../components/RemoteStatus';
import React from 'react';
import AdminLayout from '../layouts/AdminLayout';
import AdminStatCard from '../components/AdminStatCard';
import { getStoredProducts, getStoredOrders, getStoredUsers } from '../data/data';

const loadProducts = () => getStoredProducts(true);
const AdminDashboardPage = () => {
  const productsState = useRemote(loadProducts);
  const products = productsState.data;
  const ordersState = useRemote(getStoredOrders);
  const orders = ordersState.data;
  const usersState = useRemote(getStoredUsers);
  const users = usersState.data;

  const totalSales = orders.filter(o=>o.estado==='CONFIRMADA').reduce((acc, o) => acc + o.total, 0);

  return (
    <AdminLayout><RemoteStatus states={[productsState,ordersState,usersState]} />
      <h2 className="fw-bold mb-4">📊 Dashboard Administrativo</h2>
      <div className="row row-cols-1 row-cols-md-2 row-cols-lg-4 g-4 mb-5">
        <div className="col">
          <AdminStatCard title="Ventas Totales" value={`$${totalSales.toLocaleString('es-CL')}`} bg="success" icon="💰" />
        </div>
        <div className="col">
          <AdminStatCard title="Órdenes Registradas" value={orders.length} bg="primary" icon="🛒" />
        </div>
        <div className="col">
          <AdminStatCard title="Productos en Catálogo" value={products.length} bg="dark" icon="📦" />
        </div>
        <div className="col">
          <AdminStatCard title="Usuarios Totales" value={users.length} bg="secondary" icon="👥" />
        </div>
      </div>
    </AdminLayout>
  );
};

export default AdminDashboardPage;