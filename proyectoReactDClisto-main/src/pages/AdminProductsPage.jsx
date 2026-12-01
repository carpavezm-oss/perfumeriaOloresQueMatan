
import React, { useState } from 'react';
import { useRemote } from '../data/useRemote';
import RemoteStatus from '../components/RemoteStatus';
import AdminLayout from '../layouts/AdminLayout';
import Button from '../components/Button';
import Input from '../components/Input';
import {
  getStoredProducts,
  deleteProduct,
  getBrands,
  getStoredCategories,
  uploadImages,
  deleteImage,
  request,
  api,
  session
} from '../data/data';

const loadProducts = () => getStoredProducts(true);

const initialForm = {
  nombre: '',
  categoria: '',
  marca: '',
  precio: '',
  stock: '',
  descripcion: '',
  archivos: []
};

const AdminProductsPage = () => {
  const esAdmin = session()?.roles.includes('ROLE_ADMINISTRADOR');
  const productsState = useRemote(loadProducts);
  const { data: products, setData: setProducts } = productsState;

  const brands = useRemote(getBrands);
  const categories = useRemote(getStoredCategories);

  const [form, setForm] = useState(initialForm);
  const [detalleId, setDetalleId] = useState(null);
  const [error, setError] = useState('');
  const [mensaje, setMensaje] = useState('');
  const [ocupado, setOcupado] = useState(false);

  const detalle = products.find(p => p.id === detalleId);

  const actualizar = async () => {
    setProducts(await loadProducts());
  };

  const validarImagenes = (archivos, existentes = 0) => {
    if (existentes + archivos.length > 3) {
      throw Error('Solo puedes agregar hasta 3 imágenes por producto.');
    }

    for (const archivo of archivos) {
      if (!['image/jpeg', 'image/png', 'image/webp'].includes(archivo.type)) {
        throw Error('Solo se permiten imágenes JPG, PNG o WebP.');
      }

      if (archivo.size === 0 || archivo.size > 5 * 1024 * 1024) {
        throw Error('Cada imagen debe pesar entre 1 byte y 5 MB.');
      }
    }
  };

  const ejecutar = async (accion, texto) => {
    if (!esAdmin || ocupado) return;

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
        await actualizar();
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
      validarImagenes(form.archivos);

      const producto = await request(api.products, '/productos', {
        method: 'POST',
        auth: true,
        body: {
          nombre: form.nombre,
          descripcion: form.descripcion,
          precio: Number(form.precio),
          stock: Number(form.stock),
          activo: true,
          marca: {
            id: Number(form.marca)
          },
          categorias: [
            { id: Number(form.categoria) }
          ]
        }
      });

      const archivos = form.archivos;

      setForm(initialForm);
      formulario.reset();

      if (archivos.length) {
        try {
          await uploadImages(producto.id, archivos);
        } catch (e) {
          throw Error(`Producto creado. Revisa las imágenes pendientes: ${e.message}`);
        }
      }
    }, 'Producto registrado correctamente.');
  };

  const handleDelete = async id => {
    if (!esAdmin || !window.confirm('¿Eliminar este producto?')) return;

    await ejecutar(async () => {
      await deleteProduct(id);
      setDetalleId(null);
    }, 'Producto eliminado correctamente.');
  };

  const handleImages = async (producto, files) => {
    const archivos = Array.from(files);

    if (!archivos.length) return;

    await ejecutar(async () => {
      validarImagenes(archivos, producto.imagenes?.length || 0);
      await uploadImages(producto.id, archivos);
    }, 'Imágenes guardadas correctamente.');
  };

  const handleDeleteImage = async id => {
    if (!esAdmin || !window.confirm('¿Eliminar esta imagen?')) return;

    await ejecutar(async () => {
      await deleteImage(id);
    }, 'Imagen eliminada correctamente.');
  };

  const addBrand = async () => {
    if (!esAdmin) return;

    const nombre = window.prompt('Nombre de la marca');

    if (!nombre?.trim()) return;

    await ejecutar(async () => {
      await request(api.products, '/marcas', {
        method: 'POST',
        auth: true,
        body: { nombre: nombre.trim() }
      });

      brands.setData(await getBrands());
    }, 'Marca registrada correctamente.');
  };

  const edit = async p => {
    if (!esAdmin) return;

    const nombre = window.prompt('Nombre', p.nombre);

    if (!nombre?.trim()) return;

    const precio = window.prompt('Precio', p.precio);

    if (precio === null) return;

    const stock = window.prompt('Stock', p.stock);

    if (stock === null) return;

    if (!Number.isFinite(Number(precio)) ||
        Number(precio) <= 0 ||
        !Number.isInteger(Number(stock)) ||
        Number(stock) < 0) {
      setError('El precio o el stock no son válidos.');
      return;
    }

    await ejecutar(async () => {
      await request(api.products, `/productos/${p.id}`, {
        method: 'PATCH',
        auth: true,
        body: {
          nombre: nombre.trim(),
          precio: Number(precio),
          stock: Number(stock)
        }
      });
    }, 'Producto actualizado correctamente.');
  };

  return (
    <AdminLayout>
      <RemoteStatus states={[productsState, brands, categories]} />

      <h2 className="fw-bold mb-4">
        {esAdmin ? '📦 Gestión de Productos' : '📦 Listado de Productos'}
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

      {esAdmin && (
        <div className="card shadow-sm border-0 p-4 mb-4">
          <h4 className="fw-bold mb-3">
            Añadir Nuevo Producto
          </h4>

          <form onSubmit={handleAdd} className="row g-3">
            <div className="col-md-4">
              <Input
                label="Nombre"
                value={form.nombre}
                onChange={e => setForm({
                  ...form,
                  nombre: e.target.value
                })}
                required
              />
            </div>

            <div className="col-md-4">
              <label className="form-label fw-bold">
                Categoría
              </label>

              <select
                className="form-select"
                required
                value={form.categoria}
                onChange={e => setForm({
                  ...form,
                  categoria: e.target.value
                })}
              >
                <option value="">Selecciona categoría</option>

                {categories.data.map(c => (
                  <option key={c.id} value={c.id}>
                    {c.nombre}
                  </option>
                ))}
              </select>
            </div>

            <div className="col-md-4">
              <Input
                label="Precio ($)"
                type="number"
                value={form.precio}
                onChange={e => setForm({
                  ...form,
                  precio: e.target.value
                })}
                required
              />
            </div>

            <div className="col-md-4">
              <Input
                label="Stock"
                type="number"
                value={form.stock}
                onChange={e => setForm({
                  ...form,
                  stock: e.target.value
                })}
                required
              />
            </div>

            <div className="col-md-8">
              <label className="form-label">Marca</label>

              <select
                required
                className="form-select"
                value={form.marca}
                onChange={e => setForm({
                  ...form,
                  marca: e.target.value
                })}
              >
                <option value="">Selecciona marca</option>

                {brands.data.map(b => (
                  <option key={b.id} value={b.id}>
                    {b.nombre}
                  </option>
                ))}
              </select>

              <Button
                variant="outline-dark"
                className="btn-sm mt-2"
                disabled={ocupado}
                onClick={addBrand}
              >
                Nueva marca
              </Button>
            </div>

            <div className="col-12">
              <Input
                label="Descripción"
                value={form.descripcion}
                onChange={e => setForm({
                  ...form,
                  descripcion: e.target.value
                })}
                required
              />
            </div>

            <div className="col-12">
              <label className="form-label fw-bold">
                Fotografías del producto (máximo 3)
              </label>

              <input
                className="form-control"
                type="file"
                multiple
                disabled={ocupado}
                accept="image/jpeg,image/png,image/webp"
                onChange={e => {
                  const archivos = Array.from(e.target.files);

                  try {
                    validarImagenes(archivos);
                    setForm({ ...form, archivos });
                    setError('');
                  } catch (e2) {
                    setError(e2.message);
                    setForm({ ...form, archivos: [] });
                    e.target.value = '';
                  }
                }}
              />

              <small className="text-muted">
                {form.archivos.length}/3 imágenes seleccionadas
              </small>
            </div>

            <div className="col-12">
              <Button
                type="submit"
                variant="dark"
                disabled={ocupado}
              >
                Guardar Producto
              </Button>
            </div>
          </form>
        </div>
      )}

      <div className="card shadow-sm border-0 p-3">
        <div className="table-responsive">
          <table className="table align-middle">
            <thead>
              <tr>
                <th>Imagen</th>
                <th>Nombre</th>
                <th>Categoría</th>
                <th>Precio</th>
                <th>Stock</th>
                <th>Imágenes</th>
                <th>Estado</th>
                <th>Acciones</th>
              </tr>
            </thead>

            <tbody>
              {products.map(p => (
                <tr key={p.id}>
                  <td>
                    <img
                      src={p.imagen}
                      alt={p.nombre}
                      style={{
                        width: '50px',
                        height: '50px',
                        objectFit: 'contain'
                      }}
                    />
                  </td>

                  <td className="fw-bold">{p.nombre}</td>
                  <td>{p.categoria}</td>
                  <td>${p.precio.toLocaleString('es-CL')}</td>
                  <td>{p.stock}</td>

                  <td>
                    <span className={`badge ${
                      p.imagenes?.length >= 3
                        ? 'bg-success'
                        : 'bg-secondary'
                    }`}>
                      {p.imagenes?.length || 0}/3
                    </span>
                  </td>

                  <td>{p.activo ? 'Activo' : 'Inactivo'}</td>

                  <td>
                    <div className="d-flex flex-wrap gap-2">
                      <Button
                        variant="outline-dark"
                        className="btn-sm"
                        onClick={() => setDetalleId(p.id)}
                      >
                        Ver detalle
                      </Button>

                      {esAdmin && (
                        <>
                          <Button
                            variant="outline-dark"
                            className="btn-sm"
                            disabled={ocupado}
                            onClick={() => edit(p)}
                          >
                            Editar
                          </Button>

                          <Button
                            variant="outline-danger"
                            className="btn-sm"
                            disabled={ocupado}
                            onClick={() => handleDelete(p.id)}
                          >
                            Eliminar
                          </Button>
                        </>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {detalle && (
        <div className="card shadow-sm border-0 p-4 mt-4">
          <div className="d-flex justify-content-between align-items-center mb-4">
            <h4 className="fw-bold mb-0">
              Detalle del producto
            </h4>

            <Button
              variant="outline-dark"
              onClick={() => setDetalleId(null)}
            >
              Cerrar
            </Button>
          </div>

          <h3>{detalle.nombre}</h3>

          <p><strong>Marca:</strong> {detalle.marca?.nombre}</p>
          <p><strong>Categoría:</strong> {detalle.categoria}</p>
          <p><strong>Precio:</strong> ${detalle.precio.toLocaleString('es-CL')}</p>
          <p><strong>Stock:</strong> {detalle.stock}</p>
          <p><strong>Descripción:</strong> {detalle.descripcion}</p>

          <hr />

          <h5 className="fw-bold mb-3">
            Fotografías ({detalle.imagenes?.length || 0}/3)
          </h5>

          <div className="row g-3 mb-4">
            {(detalle.imagenes || []).map((imagen, index) => (
              <div className="col-md-4" key={imagen.id}>
                <div className="card h-100 p-3 text-center">
                  <img
                    src={imagen.url}
                    alt={detalle.nombre}
                    className="img-fluid mb-3"
                    style={{
                      height: '220px',
                      objectFit: 'contain'
                    }}
                  />

                  <p className="fw-bold">
                    {index === 0
                      ? 'Imagen principal'
                      : `Imagen ${index + 1}`}
                  </p>

                  {esAdmin && (
                    <Button
                      variant="outline-danger"
                      disabled={ocupado}
                      onClick={() => handleDeleteImage(imagen.id)}
                    >
                      Eliminar imagen
                    </Button>
                  )}
                </div>
              </div>
            ))}
          </div>

          {!detalle.imagenes?.length && (
            <p className="text-muted">
              No hay fotografías registradas.
            </p>
          )}

          {esAdmin && (detalle.imagenes?.length || 0) < 3 && (
            <div className="mt-3">
              <label className="form-label fw-bold">
                Agregar fotografías
              </label>

              <input
                type="file"
                multiple
                disabled={ocupado}
                className="form-control"
                accept="image/jpeg,image/png,image/webp"
                onChange={e => {
                  const archivos = Array.from(e.target.files);
                  e.target.value = '';
                  handleImages(detalle, archivos);
                }}
              />

              <small className="text-muted">
                Puedes agregar {3 - (detalle.imagenes?.length || 0)} imágenes más.
              </small>
            </div>
          )}
        </div>
      )}
    </AdminLayout>
  );
};

export default AdminProductsPage;
