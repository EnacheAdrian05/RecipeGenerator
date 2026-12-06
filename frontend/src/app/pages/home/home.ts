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
  userName: string | null;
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
  private readonly QUANTITY = String.raw`\d+(?:[./]\d+)?|a|an|half|one|two|three|four|five|six|seven|eight|nine|ten|
                              a few|a pinch|a dash|a bit|a handful`;
  private readonly ITEM =
    String.raw`(?:${this.QUANTITY})\s+[A-Za-z][\w .'’/]*`;

  private readonly UNIT =
    String.raw`(?:cups?|g|grams?|kg|ml|l|tbsp|tsp|oz|lb|pinch|dash|handful|cloves?|slices?|cans?|bunch(?:es)?|sticks?)`;

  private readonly ITEM_NAMED =
    String.raw`(?<quantity>${this.QUANTITY})\s+(?:(?<unit>${this.UNIT})\s+(?:of\s+)?)?(?<name>[A-Za-z][\w .'’/]*)`;

  readonly culinaryTraditions: string[] = [
    "South-East Asian", "East Asian", "Middle Eastern", "Central Asian", "South Asian (Desi)",
    "Mediterranean", "Eastern European", "Central European", "Northern European",
    "Western (Western Europe and North America)", "West African", "East African", "Central African",
    "South African", "Mexican", "Central American", "Carribean", "South American"
  ];
  readonly ingredientsPattern =
    String.raw`^\s*${this.ITEM}(\s*,\s*${this.ITEM})*\s*$`;

  private readonly itemRegex = new RegExp(this.ITEM_NAMED, 'g');

  selectedTradition: string = '';
  traditionSelected: boolean = false;
  submitted: boolean = false;
  ingredients: Ingredient[] = [];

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

  parseIngredients(rawString: string): Ingredient[] {
    const result: Ingredient[] = [];
    this.itemRegex.lastIndex = 0;

    for (const m of rawString.matchAll(this.itemRegex)) {
      const g = m.groups!;
      const unit = (g['unit'] ?? '').trim();
      const name = g['name'].trim();
      result.push({
        name,
        quantity: unit ? `${g['quantity']} ${unit}` : g['quantity'].trim(),
      });
    }
    return result;
  }

  generateRecipe(form: NgForm): void {
    this.submitted = true;

    if (!this.culinaryTraditions.includes(this.selectedTradition)) {
      this.traditionSelected = false;
      return;
    }

    this.traditionSelected = true;
    this.ingredients = this.parseIngredients(form.value.ingredients);
    
    const body: GenerateRecipeRequest = {
      userName: this.name() || null,
      culinaryTradition: this.selectedTradition,
      ingredients: this.ingredients
    };

    console.log(body)
  }
}
