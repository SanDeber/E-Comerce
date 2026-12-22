"use client";

import Link from "next/link";
import { useActionState, useState } from "react";
import { iniciarSesion, registrarse } from "@/servicios/sesion";

const TEXTOS = {
  ingreso: {
    accion: iniciarSesion,
    titulo: "Ingresá a tu cuenta",
    boton: "Ingresar",
    pregunta: "¿Todavía no tenés cuenta?",
    otro: { texto: "Creá una", href: "/registro" },
  },
  registro: {
    accion: registrarse,
    titulo: "Creá tu cuenta",
    boton: "Crear cuenta",
    pregunta: "¿Ya tenés cuenta?",
    otro: { texto: "Ingresá", href: "/ingresar" },
  },
};

export function FormularioCuenta({ tipo }: { tipo: keyof typeof TEXTOS }) {
  const { accion, titulo, boton, pregunta, otro } = TEXTOS[tipo];
  const [estado, enviar, enviando] = useActionState(accion, { email: "", mensaje: "", campos: {} });
  const [visible, setVisible] = useState(false);
  const registro = tipo === "registro";

  return (
    <div className="mx-auto w-full max-w-md px-5 py-16 lg:py-24">
      <h1 className="titulo mb-10 text-center">{titulo}</h1>
      <form action={enviar} className="space-y-7">
        {estado.mensaje && <p role="alert" className="border-l-2 border-error pl-3 text-error">{estado.mensaje}</p>}

        <Campo nombre="email" etiqueta="Mail" error={estado.campos.email}>
          <input id="email" name="email" type="email" autoComplete="email" required maxLength={254} defaultValue={estado.email} aria-describedby="email-nota" className="w-full bg-transparent py-3 outline-none" />
        </Campo>

        <Campo nombre="contrasenia" etiqueta="Contraseña" error={estado.campos.contrasenia} ayuda={registro ? "Entre 8 y 72 caracteres." : undefined}>
          <input id="contrasenia" name="contrasenia" type={visible ? "text" : "password"} autoComplete={registro ? "new-password" : "current-password"} required minLength={registro ? 8 : undefined} maxLength={72} aria-describedby="contrasenia-nota" className="w-full min-w-0 bg-transparent py-3 outline-none" />
          <button type="button" onClick={() => setVisible(!visible)} aria-pressed={visible} aria-label="Mostrar contraseña" className="cursor-pointer text-sm text-gris">
            {visible ? "Ocultar" : "Mostrar"}
          </button>
        </Campo>

        <button disabled={enviando} className="boton boton-lleno w-full">{enviando ? "Un momento…" : boton}</button>
      </form>
      <p className="mt-10 text-center">
        {pregunta} <Link href={otro.href} className="enlace">{otro.texto}</Link>
      </p>
    </div>
  );
}

interface CampoProps {
  nombre: string;
  etiqueta: string;
  error?: string;
  ayuda?: string;
  children: React.ReactNode;
}

function Campo({ nombre, etiqueta, error, ayuda, children }: CampoProps) {
  return (
    <div>
      <label htmlFor={nombre} className="text-sm">{etiqueta}</label>
      <div className={`flex items-center gap-3 border-b focus-within:shadow-[0_1px_0_0_var(--color-tinta)] ${error ? "border-error" : "border-tinta"}`}>{children}</div>
      <p id={`${nombre}-nota`} className={`mt-2 text-sm empty:hidden ${error ? "text-error" : "text-gris"}`}>{error ?? ayuda}</p>
    </div>
  );
}
