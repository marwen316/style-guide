import {Component,isDevMode} from '@angular/core';
import {bootstrapApplication} from '@angular/platform-browser';
import {FormsModule} from '@angular/forms';
import {provideServiceWorker} from '@angular/service-worker';
@Component({selector:'app-root',imports:[FormsModule],template:`
<header><strong>STYLE GUIDE</strong><button (click)="en=!en">{{en?'FR':'EN'}}</button></header>
<main><aside><small>PERSONAL STYLING / 01</small><h1>{{en?'Style starts with you.':'Le style commence avec vous.'}}</h1><p>{{en?'Discover your personal wardrobe.':'Découvrez votre univers vestimentaire.'}}</p></aside>
<section><h2>{{en?'Your profile':'Votre profil'}}</h2><form (ngSubmit)="save()">
<label>{{en?'First name':'Prénom'}}<input name="firstName" [(ngModel)]="profile.firstName" required maxlength="80"></label>
<div class="pair"><label>{{en?'Age':'Âge'}}<input type="number" name="age" [(ngModel)]="profile.age" min="18" max="120" required></label><label>{{en?'Gender':'Sexe'}}<select name="sex" [(ngModel)]="profile.sex"><option value="female">{{en?'Female':'Féminin'}}</option><option value="male">{{en?'Male':'Masculin'}}</option></select></label></div>
<div class="pair"><label>{{en?'Height (cm)':'Taille (cm)'}}<input type="number" name="height" [(ngModel)]="profile.height" min="100" max="250" required></label><label>{{en?'Weight (kg)':'Poids (kg)'}}<input type="number" name="weight" [(ngModel)]="profile.weight" min="25" max="400" required></label></div>
<label>{{en?'Maximum outfit budget (€)':'Budget maximal par tenue (€)'}}<input type="number" name="budget" [(ngModel)]="profile.budget" min="1" required></label>
<label>{{en?'Favorite colors (comma separated)':'Couleurs préférées (séparées par des virgules)'}}<input name="colors" [(ngModel)]="colors" required></label>
<fieldset><legend>{{en?'Preferred styles (optional)':'Styles préférés (facultatif)'}}</legend>@for(style of styles;track style){<label class="choice"><input type="checkbox" [checked]="selected.includes(style)" (change)="toggle(style)">{{style}}</label>}</fieldset>
<p class="note">{{en?'Prototype: photos, accounts and AI are not enabled yet.':'Prototype : photos, comptes et IA ne sont pas encore activés.'}}</p>
<button type="submit">{{en?'Validate profile':'Valider le profil'}}</button><p role="status">{{status}}</p></form></section></main>`})
class App {
 en=false; colors=''; selected:string[]=[]; styles=['Old Money','Smart Casual','Streetwear','Classic','Minimalist','Sportswear','Quiet Luxury','Vintage','Casual']; status='';
 profile={firstName:'',age:30,sex:'male',height:175,weight:70,budget:200};
 toggle(s:string){this.selected=this.selected.includes(s)?this.selected.filter(x=>x!==s):[...this.selected,s];}
 async save(){try{const r=await fetch('/api/profile/validate',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({...this.profile,colors:this.colors.split(',').map(x=>x.trim()).filter(Boolean),styles:this.selected})});this.status=r.ok?(this.en?'Profile validated, not stored.':'Profil validé, non enregistré.'):(this.en?'Invalid profile.':'Profil invalide.');}catch{this.status=this.en?'Service unavailable.':'Service indisponible.';}}
}
bootstrapApplication(App,{providers:[provideServiceWorker('ngsw-worker.js',{enabled:!isDevMode()})]}).catch(console.error);