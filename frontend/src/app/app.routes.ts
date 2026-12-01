import { Routes } from '@angular/router';
import { DashboardComponent } from './pages/dashboard.component';
import { CvEditorComponent } from './pages/cv-editor.component';
import { PublicCvComponent } from './pages/public-cv.component';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: '', component: DashboardComponent, title: 'CV Studio | Overzicht' },
  { path: 'cv/:slug', component: PublicCvComponent, title: 'CV Studio | Gedeeld profiel' },
  { path: 'cvs/new', component: CvEditorComponent, canActivate: [authGuard], title: 'CV Studio | Nieuw CV' },
  { path: 'cvs/:slug/edit', component: CvEditorComponent, canActivate: [authGuard], title: 'CV Studio | CV bewerken' },
  { path: '**', redirectTo: '' },
];
