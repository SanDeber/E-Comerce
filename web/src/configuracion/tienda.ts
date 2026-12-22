/**
 * Lo que cambia de un local a otro: nombre, contacto y versión contratada.
 * El nombre y los datos de contacto son provisorios.
 */

type Version = "TOP" | "MID" | "LOW";

const FUNCIONES: Record<Version, { cuentas: boolean; favoritos: boolean; carrito: boolean }> = {
  TOP: { cuentas: true, favoritos: true, carrito: true },
  // La compra de MID todavía no está definida: por ahora se consulta por WhatsApp.
  MID: { cuentas: false, favoritos: false, carrito: false },
  LOW: { cuentas: false, favoritos: false, carrito: false },
};

function versionActual(): Version {
  const version = process.env.NEXT_PUBLIC_VERSION;
  return version === "MID" || version === "LOW" ? version : "TOP";
}

export const tienda = {
  nombre: "TU MARCA",
  descripcion: "Ropa y accesorios para todos los días.",
  funciones: FUNCIONES[versionActual()],
  contacto: {
    whatsapp: "https://wa.me/5490000000000",
    instagram: "https://www.instagram.com/",
    facebook: "https://www.facebook.com/",
    email: "hola@example.com",
    horario: "Lunes a viernes de 10 a 19 h",
  },
};
