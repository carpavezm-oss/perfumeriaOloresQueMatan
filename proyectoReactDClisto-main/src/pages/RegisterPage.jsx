// src/pages/RegisterPage.jsx
import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import MainLayout from '../layouts/MainLayout';
import Input from '../components/Input';
import Button from '../components/Button';
import { addUser } from '../data/data';

const RegisterPage = () => {
  const navigate = useNavigate();
  const [form, setForm] = useState({ nombre: '', apellido: '', rut: '', email: '', password: '' });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(false);

  const handleRegister = async (e) => { e.preventDefault(); setError(''); try { await addUser({nombre:form.nombre.trim(),apellido:form.apellido.trim(),rut:form.rut.trim(),correo:form.email.trim(),password:form.password});setSuccess(true);navigate('/login'); } catch(e){setError(e.message);} };

  return (
    <MainLayout>
      <div className="row justify-content-center py-5">
        <div className="col-md-5">
          <div className="card shadow-sm border-0 p-4">
            <h2 className="fw-bold mb-4 text-center">📝 Crear Cuenta</h2>

            {error && <div className="alert alert-danger py-2">{error}</div>}
            {success && (
              <div className="alert alert-success py-2">
                ¡Registro exitoso! Redirigiendo al inicio de sesión...
              </div>
            )}

            <form onSubmit={handleRegister}>
<Input label="RUT" value={form.rut} onChange={e=>setForm({...form,rut:e.target.value})} required />
<Input label="Apellido" value={form.apellido} onChange={e=>setForm({...form,apellido:e.target.value})} required />
              <Input
                label="Nombre"
                value={form.nombre}
                onChange={(e) => setForm({ ...form, nombre: e.target.value })}
                required
              />
              <Input
                label="Correo Electrónico"
                type="email"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                required
              />
              <Input
                label="Contraseña"
                type="password"
                value={form.password}
                onChange={(e) => setForm({ ...form, password: e.target.value })}
                required
              />
              <Button type="submit" variant="primary" className="w-100 btn-lg mt-3">
                Registrarse
              </Button>
            </form>

            <div className="text-center mt-3 small">
              ¿Ya tienes cuenta? <Link to="/login" className="fw-bold">Inicia sesión</Link>
            </div>
          </div>
        </div>
      </div>
    </MainLayout>
  );
};

export default RegisterPage;
