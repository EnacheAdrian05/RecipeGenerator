import { Component, inject } from '@angular/core';
import { RouterLink, Router, NavigationEnd } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { filter, map } from 'rxjs';

@Component({
  selector: 'my-header',
  imports: [RouterLink],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class Header {
  private router = inject(Router);

  private currentUrl = toSignal(
    this.router.events.pipe(
      filter(e => e instanceof NavigationEnd),
      map(e => (e as NavigationEnd).urlAfterRedirects)
    ),
    { initialValue: this.router.url }
  );

  get hidden(): boolean {
    const u = this.currentUrl();
    return u.startsWith('/login') || u.startsWith('/register');
  }

  get currentPath(): string {
    return this.currentUrl().split('?')[0].split('#')[0];
  }

  isCurrent(path: string): boolean {
    return this.currentPath === path;
  }

  get isLoggedIn(): boolean {
    const query = this.currentUrl().split('?')[1] ?? '';
    const params = new URLSearchParams(query.split('#')[0]);
    const user = params.get('user');
    return !!user && user.trim() !== '';
  }
}