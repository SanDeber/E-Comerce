"use server";

import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import type { BaseResponse, Sesion } from "@/tipos/api";

export interface EstadoFormulario {
  email: string;
  mensaje: string;
  /** Mensaje de error de cada campo. */
  campos: Record<string, string>;
}

const API_URL = process.env.API_URL ?? "http://localhost:8080";
const COOKIES = { token: "token", refresh: "refresh_token", email: "email" };

async function autenticar(ruta: "login" | "registro", form: FormData): Promise<EstadoFormulario> {
  const email = String(form.get("email") ?? "").trim();
  const contrasenia = String(form.get("contrasenia") ?? "");

  let respuesta: BaseResponse<Sesion>;
  try {
    const http = await fetch(`${API_URL}/api/auth/${ruta}`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, contrasenia }),
    });
    respuesta = await http.json();
  } catch {
    return {
      email,
      mensaje: "No pudimos conectarnos con la tienda. Probá de nuevo en unos minutos.",
      campos: {},
    };
  }

  if (!respuesta.exito || !respuesta.datos) {
    return {
      email,
      mensaje: respuesta.mensaje,
      campos: Object.fromEntries((respuesta.errores ?? []).map((e) => [e.campo, e.mensaje])),
    };
  }

  // Los tokens van en cookies que el código del navegador no puede leer.
  const { datos } = respuesta;
  const almacen = await cookies();
  const guardar = (nombre: string, valor: string, vence: string) =>
    almacen.set(nombre, valor, {
      httpOnly: true,
      sameSite: "lax",
      secure: process.env.NODE_ENV === "production",
      path: "/",
      expires: new Date(vence),
    });
  guardar(COOKIES.token, datos.token, datos.tokenVence);
  guardar(COOKIES.refresh, datos.refreshToken, datos.refreshTokenVence);
  guardar(COOKIES.email, datos.email, datos.refreshTokenVence);
  redirect("/cuenta");
}

export async function iniciarSesion(_: EstadoFormulario, form: FormData) {
  return autenticar("login", form);
}

export async function registrarse(_: EstadoFormulario, form: FormData) {
  return autenticar("registro", form);
}

export async function cerrarSesion() {
  const almacen = await cookies();
  Object.values(COOKIES).forEach((nombre) => almacen.delete(nombre));
  redirect("/");
}
