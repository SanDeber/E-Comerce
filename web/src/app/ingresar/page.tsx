import type { Metadata } from "next";
import { FormularioCuenta } from "@/componentes/FormularioCuenta";

export const metadata: Metadata = { title: "Ingresar" };

export default function PaginaIngresar() {
  return <FormularioCuenta tipo="ingreso" />;
}
