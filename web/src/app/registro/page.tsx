import type { Metadata } from "next";
import { FormularioCuenta } from "@/componentes/FormularioCuenta";

export const metadata: Metadata = { title: "Crear cuenta" };

export default function PaginaRegistro() {
  return <FormularioCuenta tipo="registro" />;
}
