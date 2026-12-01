
import placeholder from '../assets/hero.png';

export const api = {
  products: import.meta.env.VITE_PRODUCTS_URL || 'http://localhost:8081',
  images: import.meta.env.VITE_IMAGES_URL || 'http://localhost:8082',
  content: import.meta.env.VITE_CONTENT_URL || 'http://localhost:8083',
  sales: import.meta.env.VITE_SALES_URL || 'http://localhost:8084'
};

export function session() {
  try {
    const s = JSON.parse(sessionStorage.getItem('oqm_session'));
    return s && s.exp > Date.now() ? s : null;
  } catch {
    return null;
  }
}

export function logout() {
  sessionStorage.removeItem('oqm_session');
}

export async function request(base, path, {
  method = 'GET',
  body,
  auth = false
} = {}) {
  const headers = {
    Accept: 'application/json, application/hal+json'
  };

  if (auth) {
    const s = session();

    if (!s) throw Error('Inicia sesión primero.');

    headers.Authorization = `Bearer ${s.token}`;
  }

  if (body !== undefined && !(body instanceof FormData)) {
    headers['Content-Type'] = 'application/json';
  }

  let res;

  try {
    res = await fetch(base + '/api/v1' + path, {
      method,
      headers,
      body: body === undefined
        ? undefined
        : body instanceof FormData
          ? body
          : JSON.stringify(body)
    });
  } catch {
    throw Error(`No se pudo conectar con ${base}. Comprueba el servidor y CORS.`);
  }

  if (!res.ok) {
    let data = {};

    try {
      data = await res.json();
    } catch {}

    throw Error(data.mensaje || data.detail || ({
      401: 'Credenciales incorrectas o sesión vencida',
      403: 'No tienes permisos',
      404: 'Registro no encontrado',
      409: 'Conflicto de datos'
    }[res.status] || `Error HTTP ${res.status}`));
  }

  return res.status === 204 ? null : res.json();
}

export function collection(data) {
  if (Array.isArray(data)) return data;

  if (Array.isArray(data?.content)) return data.content;

  return Object.values(data?._embedded || {}).find(Array.isArray) || [];
}

const list = async (base, path, auth = false) =>
  collection(await request(base, path, { auth }));

export const slug = name =>
  String(name || '')
    .toLowerCase()
    .trim()
    .replace(/^perfumes?\s+/, '')
    .replace(/^ofertas?.*$/, 'ofertas');

export const getStoredCategories = async () => {
  const categorias = await list(api.products, '/categorias');

  let productos = [];

  try {
    productos = await getStoredProducts();
  } catch {}

  const preferencias = {
    hombre: 'Dior Sauvage',
    mujer: 'Good Girl',
    unisex: 'CK One'
  };

  return categorias.map(c => {
    const categoriaSlug = slug(c.nombre);

    const disponibles = productos.filter(p =>
      p.categorySlugs.includes(categoriaSlug) &&
      p.imagenes.length > 0
    );

    const producto = disponibles.find(p =>
      p.nombre === preferencias[categoriaSlug]
    ) || disponibles[0];

    const imagen = categoriaSlug === 'ofertas'
      ? producto?.imagenes[1]?.url || producto?.imagenes[0]?.url
      : producto?.imagenes[0]?.url;

    return {
      ...c,
      slug: categoriaSlug,
      imagen: imagen || ''
    };
  });
};

export const getBrands = () =>
  list(api.products, '/marcas');

export const getStoredProducts = async (admin = false) => {
  const products = await list(
    api.products,
    admin ? '/productos' : '/productos/activos',
    admin
  );

  const images = await list(api.images, '/imagenes');

  return products.map(p => {
    const cats = (p.categorias || []).map(c => slug(c.nombre));

    const imagenes = images
      .filter(i => Number(i.productoId) === Number(p.id))
      .sort((a, b) => a.id - b.id)
      .map(i => ({
        ...i,
        url: `${api.images}/api/v1/imagenes/${i.id}/contenido`
      }));

    return {
      ...p,
      descripcion: p.descripcion || '',
      categoria: cats.find(c => c !== 'ofertas') || cats[0] || '',
      categorySlugs: cats,
      esOferta: cats.includes('ofertas'),
      precioOferta: p.precio,
      imagen: imagenes[0]?.url || placeholder,
      imagenes
    };
  });
};

export const getStoredBlogs = async (admin = false) =>
  (await list(
    api.content,
    '/contenido/blogs' + (admin ? '/admin' : ''),
    admin
  )).map(b => ({
    ...b,
    imagen: b.imagen || placeholder
  }));

export const getStoredUsers = async () =>
  (await list(api.products, '/usuarios', true)).map(u => ({
    ...u,
    email: u.correo,
    rol: (u.roles || []).map(r => r.nombre).join(', '),
    estado: u.activo ? 'Activo' : 'Inactivo'
  }));

export const getStoredOrders = async () =>
  (await list(api.sales, '/boletas', true)).map(o => ({
    ...o,
    cliente: o.correo,
    fecha: o.fecha?.slice(0, 10) || '',
    total: o.total || 0
  }));

export const addCategory = async c => {
  await request(api.products, '/categorias', {
    method: 'POST',
    body: {
      nombre: c.nombre,
      descripcion: c.descripcion
    },
    auth: true
  });

  return getStoredCategories();
};

export const deleteCategory = async id => {
  await request(api.products, `/categorias/${id}`, {
    method: 'DELETE',
    auth: true
  });

  return getStoredCategories();
};

export const addProduct = async p => {
  const created = await request(api.products, '/productos', {
    method: 'POST',
    auth: true,
    body: {
      nombre: p.nombre,
      descripcion: p.descripcion,
      precio: p.precio,
      stock: p.stock,
      activo: true,
      marca: {
        id: Number(p.marca)
      },
      categorias: [
        { id: Number(p.categoria) }
      ]
    }
  });

  if (p.archivo) {
    try {
      await uploadImage(created.id, p.archivo);
    } catch (e) {
      throw Error(`Producto ${created.id} creado, pero imagen no subida: ${e.message}.`);
    }
  }

  return getStoredProducts(true);
};

export const uploadImage = async (id, file) => {
  const body = new FormData();

  body.append('archivo', file);

  return request(api.images, `/imagenes?productoId=${id}`, {
    method: 'POST',
    auth: true,
    body
  });
};

export const uploadImages = async (id, files) => {
  const resultados = [];

  for (const file of Array.from(files)) {
    resultados.push(await uploadImage(id, file));
  }

  return resultados;
};

export const deleteImage = async id =>
  request(api.images, `/imagenes/${id}`, {
    method: 'DELETE',
    auth: true
  });

export const deleteProduct = async id => {
  await request(api.products, `/productos/${id}`, {
    method: 'DELETE',
    auth: true
  });

  return getStoredProducts(true);
};

export const deleteUser = async id => {
  await request(api.products, `/usuarios/${id}`, {
    method: 'DELETE',
    auth: true
  });

  return getStoredUsers();
};

export const addBlog = async body => {
  await request(api.content, '/contenido/blogs', {
    method: 'POST',
    body,
    auth: true
  });

  return getStoredBlogs(true);
};

export const deleteBlog = async id => {
  await request(api.content, `/contenido/blogs/${id}`, {
    method: 'DELETE',
    auth: true
  });

  return getStoredBlogs(true);
};

export const addUser = body =>
  request(api.products, '/usuarios', {
    method: 'POST',
    body
  });

export async function login(correo, password) {
  const result = await request(api.products, '/auth/login', {
    method: 'POST',
    body: { correo, password }
  });

  const payload = JSON.parse(
    atob(result.token.split('.')[1]
      .replace(/-/g, '+')
      .replace(/_/g, '/'))
  );

  const s = {
    token: result.token,
    correo: result.correo,
    roles: result.roles,
    exp: payload.exp * 1000
  };

  sessionStorage.setItem('oqm_session', JSON.stringify(s));

  return s;
}

export const addOrder = body =>
  request(api.sales, '/boletas', {
    method: 'POST',
    body,
    auth: true
  });
