# PollingappClient

This project was generated using [Angular CLI](https://github.com/angular/angular-cli) version 21.0.0.

The application connects to the polling app's Spring Boot API. Users can create and vote on polls, save polls to their account, and manage their profile.

## Development server

To start a local development server, run:

```bash
ng serve
OR
npm install
npm start
```

Use Node.js 20.19+, 22.12+, or 24+. Once the server is running, open your browser and navigate to `http://localhost:4200/`. The application will automatically reload whenever you modify any of the source files.

The frontend currently sends API requests to `http://localhost:8080`. Start the backend separately using the setup instructions in the root README. The backend allows `http://localhost:4200` by default; configure `CORS_ALLOWED_ORIGINS` when using a different frontend origin.

## Code scaffolding

Angular CLI includes powerful code scaffolding tools. To generate a new component, run:

```bash
ng generate component component-name
```

For a complete list of available schematics (such as `components`, `directives`, or `pipes`), run:

```bash
ng generate --help
```

## Building

To build the project run:

```bash
ng build
```

This will compile your project and store the build artifacts in the `dist/` directory. By default, the production build optimizes your application for performance and speed.

## Running unit tests

To execute unit tests with [Vitest](https://vitest.dev/), use the following command:

```bash
npm test -- --watch=false
```

Run the frontend lint, type, formatting, and test checks with:

```bash
ng test
OR
npm run validate
```

## Running end-to-end tests

For end-to-end (e2e) testing, run:

```bash
ng e2e
```

Angular CLI does not come with an end-to-end testing framework by default. You can choose one that suits your needs.

## Additional Resources

For more information on using the Angular CLI, including detailed command references, visit the [Angular CLI Overview and Command Reference](https://angular.dev/tools/cli) page.
