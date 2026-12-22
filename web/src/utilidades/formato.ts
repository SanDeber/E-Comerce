const pesos = new Intl.NumberFormat("es-AR", {
  style: "currency",
  currency: "ARS",
  maximumFractionDigits: 2,
  trailingZeroDisplay: "stripIfInteger",
});

export const precio = (valor: number) => pesos.format(valor);

/** Para comparar textos sin importar mayúsculas ni tildes. */
export const normalizar = (texto: string) =>
  texto.toLowerCase().normalize("NFD").replace(/\p{M}/gu, "").trim();

const MUESTRAS: Record<string, string> = {
  blanco: "#f4f2ec",
  negro: "#1d1d1f",
  gris: "#8b8c8e",
  crudo: "#d8c9ae",
  arena: "#c9b48d",
  camel: "#b08555",
  suela: "#8a5230",
  bordo: "#701c2a",
  azul: "#48617f",
  "azul marino": "#202e4a",
  celeste: "#9db7d2",
  "verde oliva": "#5d6249",
};

/** El backend guarda el color como texto; esto lo pasa a un tono para mostrarlo. */
export const tono = (color: string) => MUESTRAS[normalizar(color)] ?? "#cfcfcf";
