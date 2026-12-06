import { Component, inject, input } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { environment } from '../../../environments/environment.development';
import { ActivatedRoute } from '@angular/router';
import { FormsModule, NgForm } from '@angular/forms';
import { map } from 'rxjs';

export interface Ingredient {
  name: string;
  quantity: string;
}

export interface GenerateRecipeRequest {
  username: string | null;
  culinaryTradition: string;
  ingredients: Ingredient[];
}

export interface GenerateRecipeResponse {
  recipe: string; timestamp: string;
}

@Component({
  selector: 'app-home',
  imports: [FormsModule],
  templateUrl: './home.html',
  styleUrls: ['./home.css'],
})
export class Home {
  private route = inject(ActivatedRoute);
  private readonly url: string = `${environment}/generate`;
  readonly culinaryTraditions: string[] = [
    "South-East Asian", "East Asian", "Middle Eastern", "Central Asian", "South Asian (Desi)",
    "Mediterranean", "Eastern European", "Central European", "Northern European",
    "Western (Western Europe and North America)", "West African", "East African", "Central African",
    "South African", "Mexican", "Central American", "Carribean", "South American"
  ];
  private readonly QUANTITY = String.raw`\d+(?:[./]\d+)?'|a|an|half|one|two|three|four|five|six|seven|eight|nine|ten|
                              a few|a pinch|a dash|a bit|a handful`
  readonly ingredientsPattern = new RegExp(
    String.raw`^\s*(${this.QUANTITY})\s+[A-Za-z][\w .'’/]*
    (\s*,\s*(${this.QUANTITY})\s+[A-Za-z][\w .'’/]*)*\s*$`
  )

  selectedTradition: string = '';
  traditionSelected: boolean = false;
  submitted: boolean = false;

  name = toSignal(
    this.route.queryParamMap.pipe(map(q => q.get("user") ?? "")),
    { initialValue: "" }
  );

  onSelectTradition(e: Event) {
    const input = (e.target as HTMLInputElement);
    const value = input.value.trim();

    for (const tradition of this.culinaryTraditions) {
      if (tradition.toUpperCase() === value.toUpperCase())
      {
        this.selectedTradition = value;
        input.value = value;
        input.readOnly = true;
      }
    }
  }

  generateRecipe(form: NgForm): void {
    this.submitted = true;

    if (!this.culinaryTraditions.includes(this.selectedTradition)) {
      this.traditionSelected = false;
      return;
    }

    this.traditionSelected = true;
  }
}
