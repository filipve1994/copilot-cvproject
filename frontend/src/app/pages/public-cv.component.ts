import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { DatePipe } from '@angular/common';
import { CvApiService } from '../core/cv-api.service';
import { CvProfile } from '../core/cv.model';
@Component({standalone:true,imports:[DatePipe],template:`<section class="public-page">@if(error()){<div class="empty-state"><h2>CV niet beschikbaar</h2><p>{{error()}}</p><a href="/">Terug naar CV Studio</a></div>}@else if(cv();as profile){<div class="public-actions"><a href="/">← CV Studio</a><button class="button primary" (click)="download()">↓ Download PDF</button></div><article class="public-sheet"><header class="public-header"><span class="eyebrow">{{profile.layoutId}}</span><h1>{{profile.name}}</h1><h2>{{profile.data.general.title}}</h2><p>{{contact(profile)}}</p></header>@if(profile.data.sections['intro']){<section><h3>PROFIEL</h3><p>{{profile.data.intro}}</p></section>}@if(profile.data.sections['skills']){<section><h3>TECHNISCHE SKILLS</h3>@for(skill of profile.data.skills;track $index){<p><strong>{{skill.category}}</strong> · {{skill.items.join(', ')}}</p>}</section>}@if(profile.data.sections['experience']){<section><h3>PROFESSIONELE ERVARING</h3>@for(exp of profile.data.experiences;track $index){<div class="public-experience"><h4>{{exp.role}} — {{exp.project}}</h4><p>{{exp.customer}} · {{exp.from}} – {{exp.to}} · {{exp.location}}</p><ul>@for(task of exp.responsibilities;track $index){<li>{{task}}</li>}</ul><p><strong>Omgeving:</strong> {{exp.environment.join(', ')}}</p></div>}</section>}<small>Laatst bijgewerkt {{profile.updatedAt|date:'dd/MM/yyyy'}}</small></article>}</section>`})
export class PublicCvComponent {
 private readonly api=inject(CvApiService);private readonly route=inject(ActivatedRoute);readonly cv=signal<CvProfile|null>(null);readonly error=signal('');slug='';
 constructor(){this.slug=this.route.snapshot.paramMap.get('slug')||'';this.api.getPublic(this.slug).subscribe({next:cv=>this.cv.set(cv),error:()=>this.error.set('Dit profiel is privé, niet gepubliceerd of bestaat niet.')});}
 contact(cv:CvProfile):string{return [cv.data.general.email,cv.data.general.phone,cv.data.general.address,cv.data.general.linkedin].filter(Boolean).join(' · ');}
 download():void{window.open(this.api.pdfUrl(this.slug,true),'_blank','noopener');}
}
