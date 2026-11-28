import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface EstudianteResp {
  id: number;
  nombre: string;
  dni: string;
  estado: string;
}

@Injectable({ providedIn: 'root' })
export class EstudianteService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/estudiantes';

  registrar(nombre: string, dni: string): Observable<EstudianteResp> {
    return this.http.post<EstudianteResp>(this.apiUrl, { nombre, dni });
  }
}
