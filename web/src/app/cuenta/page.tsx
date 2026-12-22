import type { Metadata } from "next";
import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { Suspense } from "react";
import { cerrarSesion } from "@/servicios/sesion";

export const metadata: Metadata = { title: "Mi cuenta" };

export default function PaginaCuenta() {
  return (
    <div className="flex min-h-[60vh] flex-col items-center justify-center px-5 py-20 text-center">
      <Suspense>
        <Cuenta />
      </Suspense>
    </div>
  );
}

async function Cuenta() {
  const email = (await cookies()).get("email")?.value;
  if (!email) redirect("/ingresar");
  return (
    <>
      <h1 className="titulo mb-3">Mi cuenta</h1>
      <p className="mb-9 text-gris">Ingresaste como {email}</p>
      <form action={cerrarSesion}>
        <button className="boton">Cerrar sesión</button>
      </form>
    </>
  );
}
