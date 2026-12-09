// @vitest-environment jsdom
import { test, expect } from "vitest";
import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";

import CardProducto from "../components/molecules/CardProducto";

test("El precio del producto no coincide", () => {
    render(
        <MemoryRouter>
            <CardProducto 
                id="1"
                titulo="Alimento para Perros"
                precio={25990}
                imagen="imagen.jpg"
                ruta="/detalle/1"
            />
        </MemoryRouter>
    );

    const titulo = screen.getByText("Alimento para Perros");
    const precio = screen.getByText("$99999");
    const imagen = screen.getByAltText("Alimento para Perros");

    const cardContainer = titulo.closest(".card");

    expect(cardContainer).toBeDefined();
    expect(titulo).toBeDefined();
    expect(precio).toBeDefined();
    expect(imagen).toBeDefined();
});