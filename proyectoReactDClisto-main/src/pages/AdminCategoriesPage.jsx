import { useRemote } from '../data/useRemote';
import RemoteStatus from '../components/RemoteStatus';
import React, { useState } from 'react';
import AdminLayout from '../layouts/AdminLayout';
import Button from '../components/Button';
import Input from '../components/Input';
import { getStoredCategories, addCategory, deleteCategory } from '../data/data';

const AdminCategoriesPage = () => {
  const categoriesState = useRemote(getStoredCategories);
  const {data: categories, setData: setCategories} = categoriesState;
  const [error, setError] = useState('');
  const [form, setForm] = useState({ nombre: '', slug: 'hombre', descripcion: '', imagen: '' });

  const handleAdd=async e=>{e.preventDefault();setError('');try{setCategories(await addCategory(form));setForm({nombre:'',descripcion:''});}catch(e){setError(e.message);}};
  const handleDelete=async id=>{try{setCategories(await deleteCategory(id));}catch(e){setError(e.message);}};

  return (
    <AdminLayout><RemoteStatus states={[categoriesState]} />
      <h2 className="fw-bold mb-4">🏷️ Gestión de Categorías</h2>
      
      <div className="card shadow-sm border-0 p-4 mb-4">
        <h4 className="fw-bold mb-3">Nueva Categoría</h4>

        {error && <div className="alert alert-danger mb-3">{error}</div>}

        <form onSubmit={handleAdd} className="row g-3">
          <div className="col-md-4">
            <Input label="Nombre" value={form.nombre} onChange={e => setForm({...form, nombre: e.target.value})} required />
          </div>
          <div className="col-12">
            <Input label="Descripción" value={form.descripcion} onChange={e => setForm({...form, descripcion: e.target.value})} required />
          </div>
          <div className="col-12">
            <Button type="submit" variant="dark">Añadir Categoría</Button>
          </div>
        </form>
      </div>

      <div className="card shadow-sm border-0 p-3">
        <div className="table-responsive">
          <table className="table align-middle">
            <thead>
              <tr>
                <th>Nombre</th>
                <th>Categoría (Slug)</th>
                <th>Descripción</th>
                <th>Acción</th>
              </tr>
            </thead>
            <tbody>
              {categories.map(c => (
                <tr key={c.id}>
                  <td className="fw-bold">{c.nombre}</td>
                  <td><code>{c.slug}</code></td>
                  <td>{c.descripcion}</td>
                  <td>
                    <Button variant="outline-danger" className="btn-sm" onClick={() => handleDelete(c.id)}>Eliminar</Button>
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

export default AdminCategoriesPage;
