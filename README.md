RecipeGenerator
===============

***An full-stack web application designed for your caloric needs.***

Using a customized version of the [Tholos-2B](https://huggingface.co/eschatialabs/Tholos-2B) model, the user can generate easy-to-follow recipes from the ingredients provided and the preferred culinary tradition of the final dish.  
Additionally, by creating an account, your allergies and dietary restrictions will be tracked, providing useful context for future recipes.

The source material for the allergies and restrictions can be found below:

+ EUFIC: [List Of The Most Common 14 Allergens](https://www.eufic.org/en/?ACT=115&path=global%2Fpdf%2Flist-of-the-14-most-common-food-allergens)

+ World Health Organization (Western Pacific Region): [What Should I Know About Dietary Restrictions](https://www.who.int/docs/default-source/wpro---documents/posters/food-safety/dietary-restrictions-infographic---digital---english-wpro.pdf)

+ Yale University (Chaplain's Office): [Religious Eating Guide](https://chaplain.yale.edu/faith-communities-at-yale/religious-eating-guide)

## Features
+ **Authentication** - create and access your account to generate recipes tailored to your specific dietary restrictions and allergies;
+ **Recipe Constraint Validation** - ingredient list is checked <u>post-generation</u>, preventing hallucination of forbidden ingredients in the final recipe;  
+ **Responsive and PWA Frontend** - GUI adjusts to device dimensions for improved user experience;
+ **Prompt Box** - list the required ingredients, specifying the quantity for each ingredient; and include unit of measurement if needed;
+ **Dropdown Menu** - select the culinary tradition / influence the final dish should be influenced by (East Asian, Mediterranean, Western, etc.);

## Flow Diagram

## Tech Stack

## Installation

## API Documentation