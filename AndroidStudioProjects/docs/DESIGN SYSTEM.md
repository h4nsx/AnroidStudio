# 1. Design Principles

## 1. Product First
Products are always the visual focus.
- Large product images
- Minimal distractions
- Clean cards
- Plenty of whitespace

## 2. Simplicity
Every page should answer:
- What is this?
- How much?
- Can I buy it now?
without making users think.

## 3. Friendly Technology
Not luxurious like Apple.
Not complicated like Amazon.

Instead:
- Modern
- Friendly
- Easy

## 4. Consistency
Everything follows the same spacing, radius, typography, and interaction patterns.

---

# 2. Color System

## Primary Colors
| Name | Color | Usage |
|---|---|---|
| Primary | `#FF6900` | Main CTA |
| Primary Hover | `#F55A00` | Hover |
| Primary Pressed | `#D94E00` | Click |
| Primary Container | `#FFF1E8` | Background |
| On Primary | White | Text |

## Secondary
| Name | Color |
|---|---|
| Secondary | `#FFB74D` |
| Secondary Container | `#FFF6E6` |

## Neutral
| Name | Color |
|---|---|
| White | `#FFFFFF` |
| Gray 50 | `#FAFAFA` |
| Gray 100 | `#F5F5F5` |
| Gray 200 | `#EEEEEE` |
| Gray 300 | `#E0E0E0` |
| Gray 400 | `#BDBDBD` |
| Gray 500 | `#9E9E9E` |
| Gray 600 | `#757575` |
| Gray 700 | `#616161` |
| Gray 800 | `#424242` |
| Gray 900 | `#212121` |

## Semantic
| Type | Color |
|---|---|
| Success | `#2E7D32` |
| Warning | `#F9A825` |
| Error | `#D32F2F` |
| Information | `#0288D1` |

## Background
| Type | Color |
|---|---|
| Main Background | `#FAFAFA` |
| Card | `#FFFFFF` |
| Section | `#F5F5F5` |

---

# 3. Typography
- **Font**: Inter
- **Fallback**: Roboto

## Font Scale
| Style | Size | Weight |
|---|---|---|
| Display | 48 | Bold |
| H1 | 40 | Bold |
| H2 | 32 | Bold |
| H3 | 28 | SemiBold |
| H4 | 24 | SemiBold |
| H5 | 20 | Medium |
| Body Large | 18 | Regular |
| Body | 16 | Regular |
| Small | 14 | Regular |
| Caption | 12 | Regular |

---

# 4. Spacing
Use an 8-point grid.
Never use random spacing.

| Token | Value |
|---|---|
| xs | 4 |
| sm | 8 |
| md | 16 |
| lg | 24 |
| xl | 32 |
| xxl | 48 |
| xxxl | 64 |

---

# 5. Border Radius
| Component | Radius |
|---|---|
| Button | 12 |
| Input | 12 |
| Card | 16 |
| Modal | 24 |
| Product Image | 16 |
| Badge | 999 |
| Avatar | Circle |

---

# 6. Elevation
- **Level 0**: No shadow
- **Level 1**: Buttons, Small cards
- **Level 2**: Product Cards, Dropdown
- **Level 3**: Navigation Drawer
- **Level 4**: Modal
- **Level 5**: Floating Cart

---

# 7. Buttons
- **Primary**: Orange background, White text -> `[ Buy Now ]`
- **Secondary**: Orange border, White background, Orange text -> `[ Add to Cart ]`
- **Tertiary**: No background, Orange text -> `View Details`
- **Icon Button**: Square, 48×48, Rounded

---

# 8. Input
- **Height**: 48px
- **Radius**: 12px
- **Padding**: 16px
- **Focus**: Orange border

---

# 9. Product Card
```text
┌────────────────────┐
│                    │
│ Product Image      │
│                    │
├────────────────────┤
│ Product Name       │
│ ★★★★★ (124)        │
│                    │
│ $999               │
│                    │
│ Add to Cart        │
└────────────────────┘
```
**Specifications**
- **Radius**: 16
- **Padding**: 16
- **Image Ratio**: 1:1

---

# 10. Icons
- **Style**: Outlined
- **Size**: 20, 24, 28
- **Library**: Material Symbols, Lucide Icons

---

# 11. Motion
- **Animation Duration**:
  - Fast: 150ms
  - Normal: 250ms
  - Slow: 350ms
- **Use**: Ease Out

---

# 12. Grid
- **Desktop**: 12 Columns
- **Tablet**: 8 Columns
- **Mobile**: 4 Columns

---

# 13. Container
- **Desktop**: 1280px
- **Large**: 1440px
- **Padding**: 24px

---

# 14. Component Rules
- **Cards**: Always white
- **Background**: Always light gray
- **CTA**: Always orange
- **Important Information**: Orange
- **Error**: Red
- **Success**: Green
- **Discount**: Orange badge
- **Sold Out**: Gray badge

---

# 15. Product Badge
| Type | Color | Label |
|---|---|---|
| Sale | Orange | SALE |
| New | Blue | NEW |
| Hot | Red | HOT |
| Limited | Purple | LIMITED |

---

# 16. UX Rules
**Every clickable element must have:**
- Hover
- Active
- Focus
- Disabled

**Every page must have:**
- Loading skeleton
- Empty state
- Error state
- Success feedback

---

# 17. Design Tokens (CSS Variables)
```css
:root {
  /* Brand */
  --color-primary: #FF6900;
  --color-primary-hover: #F55A00;
  --color-primary-active: #D94E00;
  --color-primary-container: #FFF1E8;

  /* Secondary */
  --color-secondary: #FFB74D;
  --color-secondary-container: #FFF6E6;

  /* Background */
  --color-background: #FAFAFA;
  --color-surface: #FFFFFF;
  --color-surface-variant: #F5F5F5;

  /* Text */
  --color-text-primary: #212121;
  --color-text-secondary: #616161;

  /* Border */
  --color-border: #E0E0E0;

  /* Semantic */
  --color-success: #2E7D32;
  --color-warning: #F9A825;
  --color-error: #D32F2F;
  --color-info: #0288D1;
}
```

---

🎯 **Final Recommendation: "Orange as an Accent, Not a Background"**

One improvement I'd make over Xiaomi's own approach is to reduce the amount of orange. Reserve it for elements that should draw the user's attention:
- Primary buttons ("Buy Now", "Checkout")
- Active navigation item
- Sale and promotion badges
- Price highlights and discounts
- Focus rings and selected states

Everything else—backgrounds, cards, navigation, forms, and content areas—should remain neutral (white and light gray). This creates a cleaner, more premium interface while preserving the energetic personality of the orange brand color.
