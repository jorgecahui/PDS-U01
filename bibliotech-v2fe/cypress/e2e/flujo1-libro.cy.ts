// Flujo 1: registrar un libro y verlo en la lista (requiere backend :8080 y front :4200)
describe('Flujo 1 - registrar un libro y verlo en la lista', () => {
  it('registra un libro nuevo y aparece en el catálogo', () => {
    const isbn = `ISBN-${Date.now()}`;

    cy.visit('/libros');
    cy.get('#isbn').type(isbn);
    cy.get('#titulo').type('Libro Cypress');
    cy.get('#autor').type('Autor Cypress');
    cy.get('#ejemplares').clear().type('3');
    cy.get('#btnGuardarLibro').click();

    cy.get('#resultado').should('contain', 'Libro registrado correctamente');
    cy.get('#tablaLibros').contains('tr.fila-libro', isbn)
      .should('contain', 'Libro Cypress')
      .and('contain', 'DISPONIBLE');
  });

  it('muestra errores si faltan datos', () => {
    cy.visit('/libros');
    cy.get('#btnGuardarLibro').click();
    cy.get('#error-isbn').should('contain', 'El ISBN es obligatorio');
    cy.get('#error-titulo').should('be.visible');
    cy.get('#error-autor').should('be.visible');
  });
});
