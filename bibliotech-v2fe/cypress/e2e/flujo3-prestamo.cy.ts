// Flujo 3: prestar un libro y ver bajar sus ejemplares
describe('Flujo 3 - prestar un libro y ver bajar sus ejemplares', () => {
  it('registra el préstamo y el catálogo muestra un ejemplar menos', () => {
    const api = Cypress.expose('apiUrl');
    const ts = Date.now();

    cy.request('POST', `${api}/libros`, {
      isbn: `ISBN-E2E-${ts}`, titulo: 'Libro E2E', autor: 'Autor', ejemplaresDisponibles: 2,
    }).then((libro) => {
      cy.request('POST', `${api}/estudiantes`, {
        nombre: 'Estudiante E2E', dni: String(ts).slice(-8),
      }).then((est) => {
        cy.visit('/prestamos');
        cy.get('#estudianteId').type(String(est.body.id));
        cy.get('#libroId').type(String(libro.body.id));
        cy.get('#btnRegistrar').click();
        cy.get('#resultado').should('contain', 'Préstamo registrado correctamente');

        cy.visit('/libros');
        cy.get('#tablaLibros').contains('tr.fila-libro', `ISBN-E2E-${ts}`)
          .find('td.ejemplares').should('have.text', '1');
      });
    });
  });
});
