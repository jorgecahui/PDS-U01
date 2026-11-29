import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface EstudianteResp {
  id: number;
  nombre: string;
  dni: string;
  estado: string;
}

@Injectable({ providedIn: 'root' })
export class EstudianteService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/estudiantes`;

  registrar(nombre: string, dni: string): Observable<EstudianteResp> {
    return this.http.post<EstudianteResp>(this.apiUrl, { nombre, dni });
  }
}
