/**
 * DATOS DE MUESTRA. Se usan hasta que el backend tenga el catálogo público (KAN-1, 2 y 3).
 * Cuando exista, se borra este archivo y se cambia solamente servicios/catalogo.ts.
 */
import type { Categoria, Producto, Sexo } from "@/tipos/api";

const NOMBRES = [
  "Remeras",
  "Camisas",
  "Buzos y sweaters",
  "Abrigos",
  "Pantalones",
  "Polleras",
  "Vestidos",
  "Accesorios",
] as const;

export const CATEGORIAS: Categoria[] = NOMBRES.map((nombre, i) => ({ id: i + 1, nombre }));

type Stock = number[] | number;

interface Articulo {
  imagen: string;
  nombre: string;
  descripcion: string;
  precio: number;
  sexo: Sexo;
  categoria: (typeof NOMBRES)[number];
  talles?: string[];
  /** Por color: el stock de cada talle, o el total si no tiene talles. */
  colores: Record<string, Stock>;
  /** El color que se destaca en el inicio, si alguno. */
  destacado?: string;
}

const LETRAS = ["S", "M", "L", "XL"];
const NUMEROS = ["38", "40", "42", "44"];

const ARTICULOS: Articulo[] = [
  {
    imagen: "tapado",
    nombre: "Tapado cruzado de paño",
    descripcion:
      "Tapado cruzado de cuatro botones, con solapa ancha y bolsillos con tapa. Largo a la rodilla y forro completo.",
    precio: 289000,
    sexo: "MUJER",
    categoria: "Abrigos",
    talles: LETRAS,
    colores: { Camel: [2, 5, 4, 1], Negro: [3, 0, 2, 2] },
  },
  {
    imagen: "vestido-lencero",
    nombre: "Vestido lencero satinado",
    descripcion:
      "Vestido midi de breteles finos y escote suelto. La tela satinada cae con vuelo desde la cintura.",
    precio: 124000,
    sexo: "MUJER",
    categoria: "Vestidos",
    talles: LETRAS,
    colores: { Bordó: [3, 4, 2, 0], Negro: [1, 6, 3, 2] },
    destacado: "Negro",
  },
  {
    imagen: "campera-inflable",
    nombre: "Campera inflable de cuello alto",
    descripcion:
      "Campera acolchada liviana con cierre completo, cuello alto y puños de punto. Abriga sin sumar peso.",
    precio: 215000,
    sexo: "UNISEX",
    categoria: "Abrigos",
    talles: LETRAS,
    colores: { "Azul marino": [4, 6, 5, 3], Bordó: [0, 2, 1, 0] },
  },
  {
    imagen: "camisa-oxford",
    nombre: "Camisa Oxford",
    descripcion:
      "Camisa clásica de algodón Oxford con bolsillo en el pecho. Se usa abierta sobre una remera o cerrada con saco.",
    precio: 78000,
    sexo: "HOMBRE",
    categoria: "Camisas",
    talles: LETRAS,
    colores: { Celeste: [5, 8, 6, 2], Blanco: [4, 7, 0, 3] },
  },
  {
    imagen: "bolso-tote",
    nombre: "Bolso tote de cuero",
    descripcion:
      "Bolso amplio de cuero granulado con manijas para llevar al hombro. Entra una notebook de 14 pulgadas.",
    precio: 198000,
    sexo: "MUJER",
    categoria: "Accesorios",
    colores: { Suela: 6, Negro: 0 },
    destacado: "Suela",
  },
  {
    imagen: "sweater",
    nombre: "Sweater de cuello redondo",
    descripcion:
      "Sweater de punto con puños, cuello y cintura en canalé. De calce relajado, para usar solo o en capas.",
    precio: 98000,
    sexo: "HOMBRE",
    categoria: "Buzos y sweaters",
    talles: LETRAS,
    colores: { Gris: [2, 6, 4, 2], Camel: [3, 3, 2, 0] },
    destacado: "Camel",
  },
  {
    imagen: "pollera-plisada",
    nombre: "Pollera plisada midi",
    descripcion: "Pollera de tablas finas con cintura ancha. Acompaña el movimiento y no se arruga.",
    precio: 89000,
    sexo: "MUJER",
    categoria: "Polleras",
    talles: LETRAS,
    colores: { Bordó: [2, 3, 3, 1], "Verde oliva": [1, 2, 0, 0] },
    destacado: "Bordó",
  },
  {
    imagen: "jean-recto",
    nombre: "Jean recto",
    descripcion: "Jean de tiro medio y pierna recta en denim rígido. Con el uso toma la forma del cuerpo.",
    precio: 92000,
    sexo: "HOMBRE",
    categoria: "Pantalones",
    talles: NUMEROS,
    colores: { Azul: [4, 6, 5, 3], Negro: [2, 4, 1, 0] },
    destacado: "Azul",
  },
  {
    imagen: "remera-lisa",
    nombre: "Remera lisa de algodón",
    descripcion: "Remera de algodón peinado con cuello redondo reforzado. Un básico que mantiene la forma.",
    precio: 32000,
    sexo: "UNISEX",
    categoria: "Remeras",
    talles: LETRAS,
    colores: { Blanco: [12, 18, 15, 6], Negro: [9, 14, 11, 4], "Verde oliva": [0, 0, 0, 0] },
  },
  {
    imagen: "buzo-capucha",
    nombre: "Buzo con capucha",
    descripcion: "Buzo de frisa con capucha, cordón y bolsillo canguro. Interior suave y calce amplio.",
    precio: 84000,
    sexo: "UNISEX",
    categoria: "Buzos y sweaters",
    talles: LETRAS,
    colores: { "Verde oliva": [3, 7, 5, 2], Negro: [4, 6, 6, 3] },
  },
  {
    imagen: "pantalon-sastrero",
    nombre: "Pantalón sastrero",
    descripcion: "Pantalón de vestir con raya marcada, pasacintos y bolsillos laterales. Corte recto al tobillo.",
    precio: 96000,
    sexo: "MUJER",
    categoria: "Pantalones",
    talles: NUMEROS,
    colores: { Negro: [3, 5, 4, 2], Arena: [2, 2, 1, 0] },
    destacado: "Arena",
  },
  {
    imagen: "remera-rayada",
    nombre: "Remera rayada de manga larga",
    descripcion: "Remera marinera de manga larga en algodón grueso, con rayas tejidas que no se borran al lavarla.",
    precio: 46000,
    sexo: "MUJER",
    categoria: "Remeras",
    talles: LETRAS,
    colores: { "Azul marino": [4, 5, 3, 1] },
  },
  {
    imagen: "camisa-lino",
    nombre: "Camisa de lino de manga corta",
    descripcion: "Camisa fresca de lino con bolsillo y botones de madera. Ideal para los días de calor.",
    precio: 69000,
    sexo: "HOMBRE",
    categoria: "Camisas",
    talles: LETRAS,
    colores: { Arena: [2, 5, 3, 2] },
    destacado: "Arena",
  },
  {
    imagen: "pollera-evase",
    nombre: "Pollera evasé de lino",
    descripcion: "Pollera larga de lino con mucho vuelo y cintura ajustada. Liviana y fácil de combinar.",
    precio: 82000,
    sexo: "MUJER",
    categoria: "Polleras",
    talles: LETRAS,
    colores: { Crudo: [0, 0, 0, 0] },
  },
  {
    imagen: "bufanda",
    nombre: "Bufanda tejida con flecos",
    descripcion: "Bufanda larga de punto grueso terminada en flecos. Suave al tacto y muy abrigada.",
    precio: 38000,
    sexo: "UNISEX",
    categoria: "Accesorios",
    colores: { Crudo: 9, Gris: 2 },
  },
  {
    imagen: "gorra",
    nombre: "Gorra de gabardina",
    descripcion: "Gorra de seis paneles en gabardina de algodón, con visera curva y ajuste trasero.",
    precio: 27000,
    sexo: "UNISEX",
    categoria: "Accesorios",
    colores: { "Verde oliva": 11 },
  },
];

const archivo = (texto: string) =>
  texto.toLowerCase().normalize("NFD").replace(/\p{M}/gu, "").replaceAll(" ", "-");

const total = (stock: Stock) =>
  typeof stock === "number" ? stock : stock.reduce((suma, n) => suma + n, 0);

/** Cada color es un producto aparte, igual que en el backend. */
export const PRODUCTOS: Producto[] = ARTICULOS.flatMap((articulo, i) => {
  const colores = Object.entries(articulo.colores);
  const id = (posicion: number) => (i + 1) * 10 + posicion + 1;

  return colores.map(([color, stock], posicion) => ({
    id: id(posicion),
    nombre: articulo.nombre,
    descripcion: articulo.descripcion,
    precio: articulo.precio,
    color,
    sexo: articulo.sexo,
    categoria: CATEGORIAS.find((c) => c.nombre === articulo.categoria)!,
    imagenes: [1, 2, 3].map((n) => {
      const referencia = `${articulo.imagen}-${archivo(color)}-${n}.webp`;
      return { referencia, url: `/muestra/${referencia}` };
    }),
    talles:
      articulo.talles?.map((talle, t) => ({ talle, stock: (stock as number[])[t] })) ?? [],
    stock: total(stock),
    stockMinimo: 3,
    destacado: articulo.destacado === color,
    variantes: colores
      .map(([otro, s], p) => ({ id: id(p), nombre: articulo.nombre, color: otro, stock: total(s) }))
      .filter((variante) => variante.color !== color),
  }));
});
