
import { useRemote } from '../data/useRemote';
import RemoteStatus from '../components/RemoteStatus';
import React, { useState } from 'react';
import AdminLayout from '../layouts/AdminLayout';
import Button from '../components/Button';
import Input from '../components/Input';
import {
  getStoredBlogs,
  deleteBlog,
  request,
  api
} from '../data/data';

const loadBlogs = () => getStoredBlogs(true);

const initialForm = {
  titulo: '',
  resumen: '',
  contenido: '',
  autor: 'Equipo Olores Que Matan'
};

const AdminBlogPage = () => {
  const blogsState = useRemote(loadBlogs);
  const { data: blogs, setData: setBlogs } = blogsState;

  const [form, setForm] = useState(initialForm);
  const [archivo, setArchivo] = useState(null);
  const [error, setError] = useState('');
  const [mensaje, setMensaje] = useState('');
  const [ocupado, setOcupado] = useState(false);

  const subirImagen = async (id, file) => {
    if (!file) return;

    if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) {
      throw Error('Solo se permiten imágenes JPG, PNG o WebP.');
    }

    if (file.size === 0 || file.size > 5 * 1024 * 1024) {
      throw Error('La imagen no puede superar los 5 MB.');
    }

    const body = new FormData();

    body.append('archivo', file);

    await request(api.images, `/imagenes/blog/${id}`, {
      method: 'PUT',
      auth: true,
      body
    });

    await request(api.content, `/contenido/blogs/${id}`, {
      method: 'PATCH',
      auth: true,
      body: {
        imagen: `${api.images}/api/v1/imagenes/blog/${id}/contenido?v=${Date.now()}`
      }
    });
  };

  const ejecutar = async (accion, texto) => {
    if (ocupado) return;

    setOcupado(true);
    setError('');
    setMensaje('');

    try {
      await accion();
      setMensaje(texto);
    } catch (e) {
      setError(e.message);
    } finally {
      try {
        setBlogs(await loadBlogs());
      } catch (e) {
        setError(anterior => anterior
          ? `${anterior} ${e.message}`
          : e.message);
      }

      setOcupado(false);
    }
  };

  const handleAdd = async e => {
    e.preventDefault();

    const formulario = e.currentTarget;

    await ejecutar(async () => {
      const blog = await request(api.content, '/contenido/blogs', {
        method: 'POST',
        auth: true,
        body: {
          ...form,
          imagen: null,
          fecha: new Date().toISOString().slice(0, 10),
          activo: true
        }
      });

      const foto = archivo;

      setForm(initialForm);
      setArchivo(null);
      formulario.reset();

      if (foto) {
        try {
          await subirImagen(blog.id, foto);
        } catch (e) {
          throw Error(`Artículo creado. Imagen pendiente: ${e.message}`);
        }
      }
    }, 'Artículo publicado correctamente.');
  };

  const handleImage = async (id, file) => {
    if (!file) return;

    await ejecutar(async () => {
      await subirImagen(id, file);
    }, 'Fotografía guardada correctamente.');
  };

  const handleDelete = async id => {
    if (!window.confirm('¿Eliminar este artículo?')) return;

    await ejecutar(async () => {
      await deleteBlog(id);

      await request(api.images, `/imagenes/blog/${id}`, {
        method: 'DELETE',
        auth: true
      });
    }, 'Artículo eliminado correctamente.');
  };

  return (
    <AdminLayout>
      <RemoteStatus states={[blogsState]} />

      <h2 className="fw-bold mb-4">
        📖 Gestión de Publicaciones del Blog
      </h2>

      {error && (
        <div className="alert alert-danger">{error}</div>
      )}

      {mensaje && (
        <div className="alert alert-success">{mensaje}</div>
      )}

      {ocupado && (
        <div className="alert alert-info">
          Procesando solicitud...
        </div>
      )}

      <div className="card shadow-sm border-0 p-4 mb-4">
        <h4 className="fw-bold mb-3">
          Añadir Nuevo Artículo
        </h4>

        <form onSubmit={handleAdd} className="row g-3">
          <div className="col-md-6">
            <Input
              label="Título del Artículo"
              value={form.titulo}
              onChange={e => setForm({
                ...form,
                titulo: e.target.value
              })}
              required
            />
          </div>

          <div className="col-md-6">
            <Input
              label="Autor"
              value={form.autor}
              onChange={e => setForm({
                ...form,
                autor: e.target.value
              })}
              required
            />
          </div>

          <div className="col-12">
            <label className="form-label fw-bold">
              Imagen destacada
            </label>

            <input
              type="file"
              className="form-control"
              accept="image/jpeg,image/png,image/webp"
              disabled={ocupado}
              onChange={e => setArchivo(e.target.files[0] || null)}
            />

            <small className="text-muted">
              JPG, PNG o WebP. Máximo 5 MB.
            </small>
          </div>

          <div className="col-12">
            <Input
              label="Resumen Breve"
              value={form.resumen}
              onChange={e => setForm({
                ...form,
                resumen: e.target.value
              })}
              required
            />
          </div>

          <div className="col-12">
            <label className="form-label fw-bold">
              Contenido Completo
            </label>

            <textarea
              className="form-control"
              rows="4"
              value={form.contenido}
              onChange={e => setForm({
                ...form,
                contenido: e.target.value
              })}
              required
            />
          </div>

          <div className="col-12">
            <Button
              type="submit"
              variant="dark"
              disabled={ocupado}
            >
              Publicar Artículo
            </Button>
          </div>
        </form>
      </div>

      <div className="card shadow-sm border-0 p-3">
        <div className="table-responsive">
          <table className="table align-middle">
            <thead>
              <tr>
                <th>Imagen</th>
                <th>Título</th>
                <th>Autor</th>
                <th>Fecha</th>
                <th>Cambiar imagen</th>
                <th>Acción</th>
              </tr>
            </thead>

            <tbody>
              {blogs.map(b => (
                <tr key={b.id}>
                  <td>
                    <img
                      src={b.imagen}
                      alt={b.titulo}
                      style={{
                        width: '100px',
                        height: '70px',
                        objectFit: 'cover'
                      }}
                    />
                  </td>

                  <td className="fw-bold">{b.titulo}</td>
                  <td>{b.autor}</td>
                  <td>{b.fecha}</td>

                  <td>
                    <input
                      type="file"
                      className="form-control form-control-sm"
                      accept="image/jpeg,image/png,image/webp"
                      disabled={ocupado}
                      onChange={e => {
                        const file = e.target.files[0];
                        e.target.value = '';
                        handleImage(b.id, file);
                      }}
                    />
                  </td>

                  <td>
                    <Button
                      variant="outline-danger"
                      className="btn-sm"
                      disabled={ocupado}
                      onClick={() => handleDelete(b.id)}
                    >
                      Eliminar
                    </Button>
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

export default AdminBlogPage;
