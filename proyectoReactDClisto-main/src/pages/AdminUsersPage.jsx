import { useRemote } from '../data/useRemote';
import RemoteStatus from '../components/RemoteStatus';
import React, { useState } from 'react';
import AdminLayout from '../layouts/AdminLayout';
import Button from '../components/Button';
import { getStoredUsers, deleteUser } from '../data/data';

const AdminUsersPage = () => {
  const usersState = useRemote(getStoredUsers);
  const {data: users, setData: setUsers} = usersState;

  const [error,setError]=useState('');
  const handleDelete=async id=>{if(!window.confirm('¿Desactivar usuario?'))return;try{setUsers(await deleteUser(id));}catch(e){setError(e.message);}};

  return (
    <AdminLayout>{error&&<div className="alert alert-danger">{error}</div>}<RemoteStatus states={[usersState]} />
      <h2 className="fw-bold mb-4">👥 Gestión de Usuarios</h2>
      <div className="card shadow-sm border-0 p-3">
        <div className="table-responsive">
          <table className="table align-middle">
            <thead>
              <tr>
                <th>Nombre</th>
                <th>Correo</th>
                <th>Rol</th>
                <th>Estado</th>
                <th>Acción</th>
              </tr>
            </thead>
            <tbody>
              {users.map(u => (
                <tr key={u.id}>
                  <td className="fw-bold">{u.nombre}</td>
                  <td>{u.email}</td>
                  <td><span className="badge bg-secondary">{u.rol}</span></td>
                  <td><span className="badge bg-success">{u.estado}</span></td>
                  <td>
                    <Button variant="outline-danger" className="btn-sm" onClick={() => handleDelete(u.id)}>Eliminar</Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </AdminLayout>
  );
};

export default AdminUsersPage;