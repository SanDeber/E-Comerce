/**
 * Único lugar de donde la web saca productos y categorías. Hoy lee los datos de muestra;
 * cuando el backend tenga el catálogo público, acá van las llamadas y el resto no cambia.
 */
import { CATEGORIAS, PRODUCTOS } from "@/datos/productos";
import type { Categoria, Pagina, Producto } from "@/tipos/api";
import type { Filtros } from "@/tipos/filtros";
import { normalizar } from "@/utilidades/formato";

export async function listarProductos(filtros: Filtros = {}): Promise<Pagina<Producto>> {
  const { categoria, sexo, color, talle, orden, tamanio = 12 } = filtros;
  const palabras = normalizar(filtros.q ?? "").split(/\s+/).filter(Boolean);

  const encontrados = PRODUCTOS.filter((p) => {
    const texto = normalizar(`${p.nombre} ${p.color} ${p.descripcion ?? ""}`);
    return (
      palabras.every((palabra) => texto.includes(palabra)) &&
      (!categoria || p.categoria.id === categoria) &&
      (!sexo || p.sexo === sexo || p.sexo === "UNISEX") &&
      (!color || p.color === color) &&
      (!talle || p.talles.some((t) => t.talle === talle && t.stock > 0))
    );
  });
  // Al buscar, primero los que coinciden por nombre y después por descripción.
  const porNombre = (p: Producto) => palabras.every((palabra) => normalizar(p.nombre).includes(palabra));
  encontrados.sort((a, b) => Number(porNombre(b)) - Number(porNombre(a)));
  if (orden === "menor") encontrados.sort((a, b) => a.precio - b.precio);
  if (orden === "mayor") encontrados.sort((a, b) => b.precio - a.precio);

  const totalPaginas = Math.ceil(encontrados.length / tamanio);
  const pagina = Math.min(Math.max(filtros.pagina ?? 0, 0), Math.max(totalPaginas - 1, 0));
  return {
    contenido: encontrados.slice(pagina * tamanio, (pagina + 1) * tamanio),
    pagina,
    tamanio,
    totalElementos: encontrados.length,
    totalPaginas,
  };
}

/**
 * Los del inicio: primero los que el administrador marcó como destacados. Si no llegan a
 * completar la fila, sigue con los más nuevos.
 */
export async function destacados(sexo: Filtros["sexo"], cantidad = 4): Promise<Producto[]> {
  const { contenido } = await listarProductos({ sexo, tamanio: 100 });
  const ordenados = contenido.toSorted((a, b) => Number(b.destacado) - Number(a.destacado));
  return elegir(ordenados, cantidad);
}

/** Productos parecidos: primero los de la misma categoría y después los del mismo público. */
export async function relacionados(producto: Producto, cantidad = 4): Promise<Producto[]> {
  const sexo = producto.sexo === "UNISEX" ? undefined : producto.sexo;
  const [categoria, publico] = await Promise.all([
    listarProductos({ categoria: producto.categoria.id, tamanio: 100 }),
    listarProductos({ sexo, tamanio: 100 }),
  ]);
  const propios = [producto.id, ...producto.variantes.map((v) => v.id)];
  const otros = [...categoria.contenido, ...publico.contenido].filter((p) => !propios.includes(p.id));
  return elegir(otros, cantidad);
}

/** Los primeros con stock, sin repetir el mismo artículo en otro color. */
function elegir(productos: Producto[], cantidad: number): Producto[] {
  const elegidos: Producto[] = [];
  for (const producto of productos) {
    const repetido = elegidos.some((e) => e.id === producto.id || e.variantes.some((v) => v.id === producto.id));
    if (!repetido && producto.stock > 0) elegidos.push(producto);
    if (elegidos.length === cantidad) break;
  }
  return elegidos;
}

export async function obtenerProducto(id: number): Promise<Producto | null> {
  return PRODUCTOS.find((p) => p.id === id) ?? null;
}

export async function listarCategorias(): Promise<Categoria[]> {
  return CATEGORIAS;
}

/** Valores que se pueden elegir en los filtros. */
export async function opcionesDeFiltros() {
  const unicos = (valores: string[]) => [...new Set(valores)];
  return {
    colores: unicos(PRODUCTOS.map((p) => p.color)).sort((a, b) => a.localeCompare(b, "es")),
    talles: unicos(PRODUCTOS.flatMap((p) => p.talles.map((t) => t.talle))),
  };
}
