import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface PrestamoResp {
  id: number;
  estado: string;
}

@Injectable({
  providedIn: 'root'
})
export class Prestamo {

  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/prestamos';

  registrarPrestamo(estudianteId: number, libroId: number): Observable<PrestamoResp> {
    const params = new HttpParams()
      .set('estudianteId', estudianteId)
      .set('libroId', libroId);

    return this.http.post<PrestamoResp>(this.apiUrl, null, { params });
  }

  devolverPrestamo(prestamoId: number): Observable<PrestamoResp> {
    return this.http.put<PrestamoResp>(`${this.apiUrl}/${prestamoId}/devolucion`, null);
  }
}
