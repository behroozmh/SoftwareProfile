import { routes } from './app.routes';

describe('application routes', () => {
  it('exposes public login and callback routes and a guarded shell', () => {
    const topLevelPaths = routes.map((route) => route.path);
    expect(topLevelPaths).toContain('login');
    expect(topLevelPaths).toContain('auth/callback');
    expect(topLevelPaths).toContain('');

    const loginRoute = routes.find((route) => route.path === 'login');
    expect(typeof loginRoute?.loadComponent).toBe('function');
    expect(loginRoute?.canActivate?.length).toBeGreaterThan(0);

    const shell = routes.find((route) => route.path === '');
    expect(shell?.canActivate?.length).toBeGreaterThan(0);
    expect(shell?.children?.map((child) => child.path)).toEqual(
      expect.arrayContaining(['dashboard', 'software', 'checklist', 'analysis', 'forbidden']),
    );
  });

  it('lazy loads every feature area', async () => {
    const shell = routes.find((route) => route.path === '');
    const children = shell?.children ?? [];
    const lazyPaths = ['dashboard', 'software', 'checklist', 'analysis'];
    for (const path of lazyPaths) {
      const child = children.find((route) => route.path === path);
      expect(child, `route ${path} should be lazy loaded`).toBeTruthy();
      expect(typeof child?.loadChildren).toBe('function');
    }

    const [dashboardModule, softwareModule, checklistModule, analysisModule] = await Promise.all([
      import('./features/dashboard/dashboard.routes'),
      import('./features/software/software.routes'),
      import('./features/checklist/checklist.routes'),
      import('./features/analysis/analysis.routes'),
    ]);
    expect(dashboardModule.DASHBOARD_ROUTES[0].path).toBe('');
    expect(softwareModule.SOFTWARE_ROUTES.map((route) => route.path)).toEqual(
      expect.arrayContaining(['', 'new', ':id', ':id/edit']),
    );
    expect(checklistModule.CHECKLIST_ROUTES.map((route) => route.path)).toEqual(
      expect.arrayContaining(['templates', 'templates/new', 'templates/:id', 'instances', 'instances/:id']),
    );
    expect(analysisModule.ANALYSIS_ROUTES.map((route) => route.path)).toEqual(
      expect.arrayContaining(['', ':softwareId']),
    );
  });
});
