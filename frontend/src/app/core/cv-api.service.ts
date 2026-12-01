import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CvProfile } from './cv.model';
@Injectable({providedIn:'root'})
export class CvApiService {
  private readonly http=inject(HttpClient); private readonly base='http://localhost:8080/api';
  list(query=''):Observable<CvProfile[]>{return this.http.get<CvProfile[]>(`${this.base}/cvs`,{params:query?{q:query}:{}});}
  get(slug:string):Observable<CvProfile>{return this.http.get<CvProfile>(`${this.base}/cvs/${encodeURIComponent(slug)}`);}
  getPublic(slug:string):Observable<CvProfile>{return this.http.get<CvProfile>(`${this.base}/public/cvs/${encodeURIComponent(slug)}`);}
  save(cv:CvProfile):Observable<CvProfile>{const payload={name:cv.name,slug:cv.slug,published:cv.published,layoutId:cv.layoutId,data:cv.data};return cv.id?this.http.put<CvProfile>(`${this.base}/cvs/${encodeURIComponent(cv.slug)}`,payload):this.http.post<CvProfile>(`${this.base}/cvs`,payload);}
  delete(slug:string):Observable<void>{return this.http.delete<void>(`${this.base}/cvs/${encodeURIComponent(slug)}`);}
  pdfUrl(slug:string,publicMode=false):string{return `${this.base}/${publicMode?'public/':''}cvs/${encodeURIComponent(slug)}/pdf`;}
}
