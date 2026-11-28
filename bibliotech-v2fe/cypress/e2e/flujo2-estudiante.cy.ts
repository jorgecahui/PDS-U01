// Flujo 2: registrar un estudiante
describe('Flujo 2 - registrar un estudiante', () => {
  it('registra un estudiante y muestra su ID', () => {
    const dni = String(Date.now()).slice(-8);

    cy.visit('/prestamos');
    cy.get('#nombre').type('Estudiante Cypress');
    cy.get('#dni').type(dni);
    cy.get('#btnRegistrarEstudiante').click();

    cy.get('#resultado').should('contain', 'Estudiante registrado con ID');
    cy.get('#resultado').should('have.class', 'correcto');
  });

  it('rechaza un DNI duplicado', () => {
    const dni = String(Date.now()).slice(-8);

    cy.visit('/prestamos');
    cy.get('#nombre').type('Primero');
    cy.get('#dni').type(dni);
    cy.get('#btnRegistrarEstudiante').click();
    cy.get('#resultado').should('contain', 'Estudiante registrado');

    cy.get('#nombre').type('Repetido');
    cy.get('#dni').type(dni);
    cy.get('#btnRegistrarEstudiante').click();
    cy.get('#resultado').should('contain', 'El DNI ya está registrado').and('have.class', 'error');
  });
});
