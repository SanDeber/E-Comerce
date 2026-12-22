/** Mismos formatos que devuelve el backend (carpeta dtos/response). */

export type Sexo = "HOMBRE" | "MUJER" | "UNISEX";

export interface BaseResponse<T> {
  exito: boolean;
  mensaje: string;
  datos: T | null;
  errores: { campo: string; mensaje: string }[];
  fecha: string;
}

export interface Pagina<T> {
  contenido: T[];
  /** Empieza en 0. */
  pagina: number;
  tamanio: number;
  totalElementos: number;
  totalPaginas: number;
}

export interface Categoria {
  id: number;
  nombre: string;
}

export interface Producto {
  id: number;
  nombre: string;
  descripcion: string | null;
  precio: number;
  color: string;
  sexo: Sexo;
  categoria: Categoria;
  /** La primera es la principal. */
  imagenes: { referencia: string; url: string }[];
  /** Vacío si el producto no tiene talles. */
  talles: { talle: string; stock: number }[];
  /** Total, sumando todos los talles. */
  stock: number;
  stockMinimo: number | null;
  /** Lo elige el administrador para mostrarlo en el inicio. */
  destacado: boolean;
  /** Los otros colores del mismo artículo. */
  variantes: { id: number; nombre: string; color: string; stock: number }[];
}

export interface Sesion {
  token: string;
  tokenVence: string;
  refreshToken: string;
  refreshTokenVence: string;
  email: string;
  rol: string;
}
