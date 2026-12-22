export const ORDENES = {
  novedades: "Novedades",
  menor: "Menor precio",
  mayor: "Mayor precio",
} as const;

export interface Filtros {
  q?: string;
  categoria?: number;
  sexo?: "HOMBRE" | "MUJER";
  color?: string;
  talle?: string;
  orden?: keyof typeof ORDENES;
  /** Empieza en 0. */
  pagina?: number;
  tamanio?: number;
}
