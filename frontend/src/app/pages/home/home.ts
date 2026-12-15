import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { environment } from '../../../environments/environment.development';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule, NgForm } from '@angular/forms';
import { map } from 'rxjs';
import { HttpClient } from '@angular/common/http';

export interface Ingredient {
  name: string;
  quantity: string;
}

export interface Recipe {
  title: string;
  ingredients: Ingredient[];
  steps: string[];
}

export interface GenerateRecipeRequest {
  userName: string | null;
  culinaryTradition: string;
  ingredients: Ingredient[];
}

export interface GenerateRecipeResponse {
  recipe: Recipe; timestamp: string;
}

@Component({
  selector: 'app-home',
  imports: [FormsModule, RouterLink],
  templateUrl: './home.html',
  styleUrls: ['./home.css'],
})
export class Home {
  private route = inject(ActivatedRoute);
  private http = inject(HttpClient);
  private readonly url: string = `${environment.apiUrl}/generate`;
  private readonly QUANTITY = [
    String.raw`\d+(?:[./]\d+)?`,
    "a few", "a pinch", "a dash", "a bit", "a handful",
    "a", "an", "half", "one", "two", "three", "four", "five",
    "six", "seven", "eight", "nine", "ten",
  ].join('|');
  private readonly UNIT =
    String.raw`(?:cups?|g|grams?|kg|ml|l|tbsp|tsp|oz|lb|pinch|dash|handful|cloves?|slices?|cans?|bunch(?:es)?|sticks?)`;
  private readonly ITEM =
    String.raw`(?:${this.QUANTITY})\s+(?:(?:${this.UNIT})\s+(?:of\s+)?)?[A-Za-z][\w .'’/]*`;
  private readonly ITEM_NAMED =
    String.raw`(?<quantity>${this.QUANTITY})\s+(?:(?<unit>${this.UNIT})\s+(?:of\s+)?)?(?<name>[A-Za-z][\w .'’/]*)`;

  readonly culinaryTraditions: string[] = [
    "South-East Asian", "East Asian", "Middle Eastern", "Central Asian", "South Asian (Desi)",
    "Mediterranean", "Eastern European", "Central European", "Northern European",
    "Western (Western Europe, North America & Australia)", "West African", "East African", "Central African",
    "South African", "Mexican", "Central American", "Carribean", "South American"
  ];
  readonly ingredientsPattern =
    String.raw`^\s*${this.ITEM}(\s*,\s*${this.ITEM})*\s*$`;

  private readonly itemRegex = new RegExp(this.ITEM_NAMED, 'g');

  selectedTradition: string = "";
  traditionSelected: boolean = false;
  submitted: boolean = false;
  ingredients: Ingredient[] = [];
  recipe: string = "";

  name = toSignal(
    this.route.queryParamMap.pipe(map(q => q.get("user") ?? "")),
    { initialValue: "" }
  );

  onSelectTradition(e: Event) {
    const input = e.target as HTMLInputElement;
    const value = input.value.trim();
    const match = this.culinaryTraditions.find(
      t => t.toUpperCase() === value.toUpperCase()
    );
    if (match) {
      this.selectedTradition = match; 
      this.traditionSelected = true;
      input.value = match;
    } 
    
    else {
      this.selectedTradition = "";
      this.traditionSelected = false;
    }
  }

  parseIngredients(rawString: string): Ingredient[] {
    const result: Ingredient[] = [];
    this.itemRegex.lastIndex = 0;

    for (const m of rawString.matchAll(this.itemRegex)) {
      const g = m.groups!;
      const unit = (g["unit"] ?? "").trim();
      const name = g["name"].trim();
      result.push({
        name,
        quantity: unit ? `${g["quantity"]} ${unit}` : g["quantity"].trim(),
      });
    }
    return result;
  }

  onIngredientsInput(e: Event): void {
    const raw = (e.target as HTMLTextAreaElement).value;
    this.ingredients = this.parseIngredients(raw);
  }

  processReceivedRecipe(recipe: Recipe): string {
    let result: string = `${recipe.title}\n\nIngredients:\n`;
    result += recipe.ingredients.map
    (ingredient => `\t• ${ingredient.name}: ${ingredient.quantity}`).join("\n");
    result += "\n\nCooking steps: \n";
    result += recipe.steps.map
    (step => `${recipe.steps.indexOf(step) + 1}. ${step}`).join("\n");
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
    this.recipe = "Loading recipe...";

    const body: GenerateRecipeRequest = {
      userName: this.name() || null,
      culinaryTradition: this.selectedTradition,
      ingredients: this.ingredients
    };

    this.http
      .post<GenerateRecipeResponse>(this.url, body)
      .subscribe({
        next: (res) => { this.recipe = this.processReceivedRecipe(res.recipe); },
        error: (err) => {
          console.error(err);
          this.recipe = 'Failed to generate recipe. Please try again.';
        },
      });
  }

  resetSubmitted(): void {
    this.submitted = false;
  }
}