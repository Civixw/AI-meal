<!-- Design System -->
<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>AI Smart Recipe Assistant</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<script id="tailwind-config">
      tailwind.config = {
        darkMode: "class",
        theme: {
          extend: {
            "colors": {
                    "surface-container": "#eeeeed",
                    "surface-container-low": "#f4f3f2",
                    "inverse-surface": "#2f3130",
                    "outline-variant": "#e0c0b2",
                    "surface-variant": "#e3e2e1",
                    "inverse-on-surface": "#f1f0f0",
                    "secondary": "#006e1c",
                    "error": "#ba1a1a",
                    "tertiary-fixed": "#ffddb4",
                    "error-container": "#ffdad6",
                    "on-primary": "#ffffff",
                    "primary": "#a14000",
                    "inverse-primary": "#ffb694",
                    "surface-container-high": "#e9e8e7",
                    "on-secondary-fixed-variant": "#005313",
                    "on-primary-fixed": "#351000",
                    "tertiary-fixed-dim": "#ffb954",
                    "primary-fixed-dim": "#ffb694",
                    "surface-container-lowest": "#ffffff",
                    "on-secondary-container": "#00731e",
                    "secondary-fixed": "#94f990",
                    "surface-dim": "#dadad9",
                    "primary-container": "#f26d21",
                    "surface-container-highest": "#e3e2e1",
                    "primary-fixed": "#ffdbcc",
                    "on-secondary": "#ffffff",
                    "on-primary-container": "#521d00",
                    "surface": "#faf9f8",
                    "on-surface-variant": "#584238",
                    "on-tertiary": "#ffffff",
                    "on-error": "#ffffff",
                    "secondary-fixed-dim": "#78dc77",
                    "on-tertiary-fixed": "#291800",
                    "secondary-container": "#91f78e",
                    "surface-tint": "#a14000",
                    "tertiary": "#835500",
                    "on-background": "#1a1c1c",
                    "background": "#faf9f8",
                    "outline": "#8c7166",
                    "on-error-container": "#93000a",
                    "on-tertiary-fixed-variant": "#633f00",
                    "on-secondary-fixed": "#002204",
                    "on-tertiary-container": "#422800",
                    "surface-bright": "#faf9f8",
                    "on-surface": "#1a1c1c"
            },
            "borderRadius": {
                    "DEFAULT": "1rem",
                    "lg": "2rem",
                    "xl": "3rem",
                    "full": "9999px"
            },
            "spacing": {
                    "xl": "32px",
                    "lg": "24px",
                    "margin-desktop": "32px",
                    "baseline": "4px",
                    "gutter": "16px",
                    "md": "16px",
                    "xs": "4px",
                    "margin-tablet": "24px",
                    "margin-mobile": "16px",
                    "sm": "8px"
            },
            "fontFamily": {
                    "headline-lg": ["Inter"],
                    "display-lg": ["Inter"],
                    "label-sm": ["Inter"],
                    "body-md": ["Inter"],
                    "title-md": ["Inter"],
                    "headline-md": ["Inter"],
                    "label-lg": ["Inter"],
                    "headline-lg-mobile": ["Inter"],
                    "title-lg": ["Inter"],
                    "body-lg": ["Inter"]
            },
            "fontSize": {
                    "headline-lg": ["32px", {"lineHeight": "40px", "fontWeight": "600"}],
                    "display-lg": ["57px", {"lineHeight": "64px", "letterSpacing": "-0.25px", "fontWeight": "700"}],
                    "label-sm": ["11px", {"lineHeight": "16px", "letterSpacing": "0.5px", "fontWeight": "500"}],
                    "body-md": ["14px", {"lineHeight": "20px", "letterSpacing": "0.25px", "fontWeight": "400"}],
                    "title-md": ["16px", {"lineHeight": "24px", "letterSpacing": "0.15px", "fontWeight": "500"}],
                    "headline-md": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                    "label-lg": ["14px", {"lineHeight": "20px", "letterSpacing": "0.1px", "fontWeight": "500"}],
                    "headline-lg-mobile": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                    "title-lg": ["22px", {"lineHeight": "28px", "fontWeight": "500"}],
                    "body-lg": ["16px", {"lineHeight": "24px", "letterSpacing": "0.5px", "fontWeight": "400"}]
            }
          },
        },
      }
    </script>
<style>
        body { font-family: 'Inter', sans-serif; -webkit-font-smoothing: antialiased; }
        .material-symbols-outlined { font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24; }
        .glass-card { background: rgba(255, 255, 255, 0.7); backdrop-filter: blur(12px); border: 1px solid rgba(255, 255, 255, 0.3); }
        .progress-ring__circle { transition: stroke-dashoffset 0.35s; transform: rotate(-90deg); transform-origin: 50% 50%; }
    </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
  </head>
<body class="bg-background text-on-surface min-h-screen pb-32">
<!-- Top App Bar -->
<header class="bg-surface dark:bg-on-surface flex justify-between items-center w-full px-margin-mobile h-16 sticky top-0 z-40">
<div class="flex items-center gap-3">
<div class="w-10 h-10 rounded-full bg-surface-variant overflow-hidden">
<img alt="User" class="w-full h-full object-cover" data-alt="A professional and friendly headshot of a smiling young adult with warm, natural lighting. The person is set against a soft-focus kitchen background with modern minimalist aesthetics, emphasizing a healthy lifestyle. The image is bright, high-key, and uses a gentle, warm color palette consistent with culinary serenity." src="https://lh3.googleusercontent.com/aida-public/AB6AXuA2inZA8OjSf15feGkHRkmCA3xTQawcz073BAu32NnpUELKDWrx_pOVwR92EZhXI5tn1X8WOZPIJk_xKaSpJ1fKkO857xSXsRHU5VeWE5w9jFYndiMb2EU1IprdGxkWZHsJHtyHP0HHimhqNKAzHIm2fR-Krr2nGjbUXKbBbqOU2PscsmsPmTx-nM8ODyeGbFm2OTlaSdnM2zq2dBeg3IOYdd2mLMwFX9HsYdlJqJNRDq2oAOugkjRvbRnrZAYC63N_640Nns_WLyBZ"/>
</div>
<span class="font-headline-md text-headline-md-mobile font-semibold text-primary dark:text-primary-fixed-dim">AI Smart Recipe</span>
</div>
<button class="w-10 h-10 flex items-center justify-center rounded-full hover:bg-surface-variant/50 transition-colors">
<span class="material-symbols-outlined text-primary">calendar_today</span>
</button>
</header>
<main class="px-margin-mobile pt-lg space-y-xl">
<!-- Header Section: Greeting & Progress -->
<section class="flex flex-col md:flex-row items-center justify-between gap-lg">
<div class="w-full">
<p class="font-title-md text-title-md text-on-surface-variant">October 24, 2023</p>
<h1 class="font-headline-lg-mobile text-headline-lg-mobile text-on-surface">Hello, User!</h1>
<p class="font-body-lg text-body-lg text-on-surface-variant mt-xs">Your kitchen is ready for some magic.</p>
</div>
<!-- Calorie Progress Card -->
<div class="w-full md:w-auto flex-shrink-0">
<div class="glass-card rounded-lg p-lg flex items-center gap-lg shadow-sm">
<div class="relative w-24 h-24">
<svg class="w-24 h-24">
<circle class="text-surface-variant" cx="48" cy="48" fill="transparent" r="40" stroke="currentColor" stroke-width="8"></circle>
<circle class="text-primary-container progress-ring__circle" cx="48" cy="48" fill="transparent" r="40" stroke="currentColor" stroke-dasharray="251.2" stroke-dashoffset="160" stroke-linecap="round" stroke-width="8"></circle>
</svg>
<div class="absolute inset-0 flex flex-col items-center justify-center">
<span class="font-title-md text-title-md font-bold">350</span>
<span class="font-label-sm text-label-sm opacity-70">kcal</span>
</div>
</div>
<div>
<h3 class="font-title-md text-title-md">Daily Intake</h3>
<p class="font-body-md text-body-md text-on-surface-variant">Goal: 2,100 kcal</p>
<div class="mt-xs inline-flex items-center text-secondary font-label-lg">
<span class="material-symbols-outlined text-[18px] mr-1">trending_up</span>
                            1,750 left
                        </div>
</div>
</div>
</div>
</section>
<!-- Meal List Section -->
<section class="space-y-md">
<h2 class="font-title-lg text-title-lg text-on-surface px-1">Today's Meals</h2>
<div class="grid grid-cols-1 md:grid-cols-3 gap-md">
<!-- Breakfast Card (Completed) -->
<div class="bg-surface-container-low border border-surface-variant rounded-lg p-md flex flex-col h-full relative overflow-hidden group">
<div class="absolute top-0 right-0 p-3">
<span class="material-symbols-outlined text-secondary font-bold" style="font-variation-settings: 'FILL' 1;">check_circle</span>
</div>
<span class="font-label-lg text-label-lg text-primary mb-1 uppercase tracking-wider">Breakfast</span>
<h3 class="font-title-md text-title-md text-on-surface pr-8">Oatmeal with Blueberries</h3>
<div class="mt-auto pt-lg flex justify-between items-center">
<span class="font-body-md text-body-md text-on-surface-variant">350 kcal</span>
<div class="w-12 h-12 rounded-full bg-surface-variant overflow-hidden">
<img alt="Oatmeal" data-alt="A close-up, high-angle shot of a ceramic bowl filled with creamy oatmeal, topped with vibrant, fresh blueberries and a drizzle of honey. The lighting is soft and natural, coming from a side window, highlighting the texture of the oats. The overall aesthetic is clean, minimalist, and serene, set against a light-toned wooden table." src="https://lh3.googleusercontent.com/aida-public/AB6AXuCah2szeupt3R_DWM9-qSpVi32hxynhQLjf0c3grDgoOnVd4M0Ip10-6WhxhP6JrQ-yMZqlr_1ENSdqWYubMT538HaYGEFhiGgPtWw9IZHwHUN5WkpnKVxxB7rJ8BsMl-SqdYNRrBX2R-Q7lehwIEc0XH4T9Neo3uiSIGLgHU4cJKV4I-AEhi3bvy1EAbDXHKyZgvNNqHa47Lnq9DChHm60qQuPSISkH1tY_-VUFqUTEWiHOBfe2F0MkYmrAZxsuQCvEv0hutfz4dbu"/>
</div>
</div>
</div>
<!-- Lunch Card (Actionable) -->
<div class="bg-surface-container-lowest border-2 border-dashed border-outline-variant rounded-lg p-md flex flex-col h-full hover:border-primary-container transition-colors group cursor-pointer">
<span class="font-label-lg text-label-lg text-on-surface-variant mb-1 uppercase tracking-wider">Lunch</span>
<h3 class="font-title-md text-title-md text-on-surface-variant italic">Waiting for recommendation</h3>
<div class="mt-auto pt-lg">
<button class="w-full bg-primary-container text-on-primary-container py-3 px-4 rounded-full font-label-lg flex items-center justify-center gap-2 group-hover:shadow-md transition-all active:scale-95">
<span class="material-symbols-outlined">auto_awesome</span>
                            Recommend
                        </button>
</div>
</div>
<!-- Dinner Card (Pending) -->
<div class="bg-surface-container-lowest border border-surface-variant rounded-lg p-md flex flex-col h-full opacity-60">
<span class="font-label-lg text-label-lg text-on-surface-variant mb-1 uppercase tracking-wider">Dinner</span>
<h3 class="font-title-md text-title-md text-on-surface-variant italic">Waiting for recommendation</h3>
<div class="mt-auto pt-lg">
<div class="flex items-center gap-2 text-on-surface-variant">
<span class="material-symbols-outlined text-[20px]">schedule</span>
<span class="font-label-lg">Available at 5:00 PM</span>
</div>
</div>
</div>
</div>
</section>
<!-- Promotional/Info Bento Grid -->
<section class="grid grid-cols-1 md:grid-cols-2 gap-md">
<div class="bg-secondary-container text-on-secondary-container p-lg rounded-lg flex flex-col justify-between min-h-[160px]">
<h3 class="font-title-lg text-title-lg max-w-[200px]">Unlock more with Pro features</h3>
<div class="flex justify-between items-end">
<button class="font-label-lg underline decoration-2 underline-offset-4">Learn More</button>
<span class="material-symbols-outlined text-4xl opacity-50">restaurant_menu</span>
</div>
</div>
<div class="bg-tertiary-fixed text-on-tertiary-fixed p-lg rounded-lg flex flex-col justify-between min-h-[160px]">
<h3 class="font-title-lg text-title-lg max-w-[200px]">Seasonal ingredients to try</h3>
<div class="flex justify-between items-end">
<div class="flex -space-x-2">
<div class="w-10 h-10 rounded-full bg-on-tertiary-fixed/10 border-2 border-tertiary-fixed"></div>
<div class="w-10 h-10 rounded-full bg-on-tertiary-fixed/20 border-2 border-tertiary-fixed"></div>
<div class="w-10 h-10 rounded-full bg-on-tertiary-fixed/30 border-2 border-tertiary-fixed"></div>
</div>
<span class="material-symbols-outlined text-4xl opacity-50">eco</span>
</div>
</div>
</section>
</main>
<!-- Contextual Floating Action Buttons -->
<div class="fixed bottom-24 right-margin-mobile left-margin-mobile z-50 flex flex-col md:flex-row gap-md pointer-events-none">
<div class="flex-1 flex justify-end gap-md pointer-events-auto">
<button class="bg-surface-container-highest text-on-surface flex items-center gap-3 px-6 py-4 rounded-full shadow-lg hover:shadow-xl transition-all active:scale-95 group border border-white/20">
<span class="material-symbols-outlined text-primary group-hover:rotate-12 transition-transform">photo_camera</span>
<span class="font-label-lg text-label-lg font-bold">Scan Ingredients</span>
</button>
<button class="bg-primary-container text-on-primary-container flex items-center gap-3 px-6 py-4 rounded-full shadow-lg hover:shadow-xl transition-all active:scale-95 group">
<span class="material-symbols-outlined group-hover:animate-pulse" style="font-variation-settings: 'FILL' 1;">auto_awesome</span>
<span class="font-label-lg text-label-lg font-bold">AI Recommend</span>
</button>
</div>
</div>
<!-- Bottom Navigation Bar -->
<nav class="fixed bottom-0 left-0 w-full flex justify-around items-center px-4 py-3 pb-safe bg-surface-container/80 backdrop-blur-md dark:bg-surface-container-highest/80 z-50 rounded-t-xl shadow-lg">
<!-- Home Active -->
<a class="flex flex-col items-center justify-center bg-primary-container text-on-primary-container dark:bg-primary-fixed-dim dark:text-on-primary-fixed rounded-full px-5 py-1 scale-95 active:scale-90 transition-transform duration-150" href="#">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 1;">home</span>
<span class="font-label-lg text-label-lg">Home</span>
</a>
<a class="flex flex-col items-center justify-center text-on-surface-variant dark:text-surface-variant p-2 hover:bg-surface-variant dark:hover:bg-inverse-surface rounded-full transition-all duration-150" href="#">
<span class="material-symbols-outlined">history</span>
<span class="font-label-lg text-label-lg">History</span>
</a>
<a class="flex flex-col items-center justify-center text-on-surface-variant dark:text-surface-variant p-2 hover:bg-surface-variant dark:hover:bg-inverse-surface rounded-full transition-all duration-150" href="#">
<span class="material-symbols-outlined">settings</span>
<span class="font-label-lg text-label-lg">Settings</span>
</a>
</nav>
<script>
        // Simple interaction for buttons
        document.querySelectorAll('button').forEach(btn => {
            btn.addEventListener('click', function() {
                const icon = this.querySelector('.material-symbols-outlined');
                if (icon) {
                    icon.classList.add('scale-125');
                    setTimeout(() => icon.classList.remove('scale-125'), 200);
                }
            });
        });

        // Atmospheric parallax on scroll for floating buttons
        window.addEventListener('scroll', () => {
            const fabContainer = document.querySelector('.fixed.bottom-24');
            const scrollVal = window.scrollY;
            if (scrollVal > 10) {
                fabContainer.style.transform = `translateY(${Math.min(scrollVal * 0.05, 10)}px)`;
                fabContainer.style.opacity = '0.95';
            } else {
                fabContainer.style.transform = 'translateY(0)';
                fabContainer.style.opacity = '1';
            }
        });
    </script>
</body></html>

<!-- 首页 - 每日食谱 -->
<!DOCTYPE html>

<html lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>AI Smart Recipe - Onboarding</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link family="Inter" href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<script id="tailwind-config">
        tailwind.config = {
          darkMode: "class",
          theme: {
            extend: {
              "colors": {
                      "surface-container": "#eeeeed",
                      "surface-container-low": "#f4f3f2",
                      "inverse-surface": "#2f3130",
                      "outline-variant": "#e0c0b2",
                      "surface-variant": "#e3e2e1",
                      "inverse-on-surface": "#f1f0f0",
                      "secondary": "#006e1c",
                      "error": "#ba1a1a",
                      "tertiary-fixed": "#ffddb4",
                      "error-container": "#ffdad6",
                      "on-primary": "#ffffff",
                      "primary": "#a14000",
                      "inverse-primary": "#ffb694",
                      "surface-container-high": "#e9e8e7",
                      "on-secondary-fixed-variant": "#005313",
                      "on-primary-fixed": "#351000",
                      "tertiary-fixed-dim": "#ffb954",
                      "primary-fixed-dim": "#ffb694",
                      "surface-container-lowest": "#ffffff",
                      "on-secondary-container": "#00731e",
                      "secondary-fixed": "#94f990",
                      "surface-dim": "#dadad9",
                      "primary-container": "#f26d21",
                      "surface-container-highest": "#e3e2e1",
                      "primary-fixed": "#ffdbcc",
                      "on-secondary": "#ffffff",
                      "on-primary-container": "#521d00",
                      "surface": "#faf9f8",
                      "on-surface-variant": "#584238",
                      "on-tertiary": "#ffffff",
                      "on-error": "#ffffff",
                      "secondary-fixed-dim": "#78dc77",
                      "on-tertiary-fixed": "#291800",
                      "secondary-container": "#91f78e",
                      "surface-tint": "#a14000",
                      "tertiary-container": "#c8881f",
                      "on-primary-fixed-variant": "#7b2f00",
                      "background": "#faf9f8",
                      "outline": "#8c7166",
                      "on-error-container": "#93000a",
                      "on-tertiary-fixed-variant": "#633f00",
                      "on-secondary-fixed": "#002204",
                      "on-tertiary-container": "#422800",
                      "surface-bright": "#faf9f8",
                      "on-surface": "#1a1c1c",
                      "tertiary": "#835500",
                      "on-background": "#1a1c1c"
              },
              "borderRadius": {
                      "DEFAULT": "1rem",
                      "lg": "2rem",
                      "xl": "3rem",
                      "full": "9999px"
              },
              "spacing": {
                      "xl": "32px",
                      "lg": "24px",
                      "margin-desktop": "32px",
                      "baseline": "4px",
                      "gutter": "16px",
                      "md": "16px",
                      "xs": "4px",
                      "margin-tablet": "24px",
                      "margin-mobile": "16px",
                      "sm": "8px"
              },
              "fontFamily": {
                      "headline-lg": ["Inter"],
                      "display-lg": ["Inter"],
                      "label-sm": ["Inter"],
                      "body-md": ["Inter"],
                      "title-md": ["Inter"],
                      "headline-md": ["Inter"],
                      "label-lg": ["Inter"],
                      "headline-lg-mobile": ["Inter"],
                      "title-lg": ["Inter"],
                      "body-lg": ["Inter"]
              },
              "fontSize": {
                      "headline-lg": ["32px", {"lineHeight": "40px", "fontWeight": "600"}],
                      "display-lg": ["57px", {"lineHeight": "64px", "letterSpacing": "-0.25px", "fontWeight": "700"}],
                      "label-sm": ["11px", {"lineHeight": "16px", "letterSpacing": "0.5px", "fontWeight": "500"}],
                      "body-md": ["14px", {"lineHeight": "20px", "letterSpacing": "0.25px", "fontWeight": "400"}],
                      "title-md": ["16px", {"lineHeight": "24px", "letterSpacing": "0.15px", "fontWeight": "500"}],
                      "headline-md": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                      "label-lg": ["14px", {"lineHeight": "20px", "letterSpacing": "0.1px", "fontWeight": "500"}],
                      "headline-lg-mobile": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                      "title-lg": ["22px", {"lineHeight": "28px", "fontWeight": "500"}],
                      "body-lg": ["16px", {"lineHeight": "24px", "letterSpacing": "0.5px", "fontWeight": "400"}]
              }
            },
          },
        }
    </script>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        body {
            font-family: 'Inter', sans-serif;
            background-color: #faf9f8;
            -webkit-tap-highlight-color: transparent;
        }
        input[type="range"]::-webkit-slider-thumb {
            -webkit-appearance: none;
            appearance: none;
            width: 20px;
            height: 20px;
            background: #a14000;
            border-radius: 50%;
            cursor: pointer;
            border: 2px solid white;
            box-shadow: 0 1px 3px rgba(0,0,0,0.2);
        }
        .active-selection {
            border: 2px solid #a14000;
            background-color: #ffdbcc;
        }
    </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
  </head>
<body class="flex flex-col min-h-screen text-on-surface">
<!-- Top Navigation Bar -->
<header class="bg-surface sticky top-0 z-40 flex justify-between items-center w-full px-margin-mobile h-16">
<div class="flex items-center gap-2">
<span class="material-symbols-outlined text-primary text-headline-md">restaurant_menu</span>
<h1 class="font-headline-md text-headline-md-mobile font-semibold text-primary">AI Smart Recipe</h1>
</div>
<button class="w-10 h-10 rounded-full bg-surface-variant flex items-center justify-center overflow-hidden">
<img alt="User Profile" class="w-full h-full object-cover" data-alt="A professional close-up portrait of a friendly, smiling chef wearing a clean white uniform. The background is a brightly lit, high-end modern kitchen with warm wooden accents and stainless steel appliances. The lighting is soft and inviting, reflecting a serene culinary atmosphere with vibrant primary orange tones in the background details." src="https://lh3.googleusercontent.com/aida-public/AB6AXuD3NyFuE_pdB5-dve0QpfFdQ7o5zkuUsn2OThDgX-_BjA4qE7_gEeAGNbhOVKxkEJ_3lJnzWA4JnakDHUnAUva-fvPGA6v0Mi6VUDQQRv5Q_2ueXCUodGuYpPVwGyQTYsFXT_94DwcVufuk7AWx38m542K_Uf8gI2yhoSDmyLgDxiEUGzo4oWo5G_IIMo-8wGxsAf4WXQIa-d6kGjj3fZbhTzG7-keM5aQLH4bcvbWDQSR1xq9Ys1LP4j1RoBKqjISyfirY3hVlQGP0"/>
</button>
</header>
<main class="flex-grow px-margin-mobile pt-lg pb-32 max-w-2xl mx-auto w-full">
<!-- Progress Indicator -->
<div class="mb-xl">
<div class="flex justify-between items-end mb-sm">
<span class="font-label-lg text-label-lg text-on-surface-variant">Step 1 of 5</span>
<span class="font-label-lg text-label-lg text-primary font-semibold">Basic Info</span>
</div>
<div class="h-2 w-full bg-surface-container rounded-full overflow-hidden">
<div class="h-full bg-primary-container w-1/5 transition-all duration-500 ease-out"></div>
</div>
</div>
<!-- Header -->
<section class="mb-xl">
<h2 class="font-headline-lg text-headline-lg-mobile text-on-surface mb-sm">Tell us about yourself</h2>
<p class="font-body-lg text-body-lg text-on-surface-variant">This helps our AI personalize your recipe recommendations for your body and goals.</p>
</section>
<!-- Onboarding Form -->
<div class="space-y-xl">
<!-- Gender Selection -->
<fieldset>
<legend class="font-title-lg text-title-lg mb-md">Gender</legend>
<div class="grid grid-cols-3 gap-md">
<label class="group cursor-pointer">
<input class="hidden peer" name="gender" type="radio" value="male"/>
<div class="flex flex-col items-center justify-center p-md bg-surface-container-low rounded-lg border-2 border-transparent peer-checked:border-primary peer-checked:bg-primary-fixed transition-all duration-200">
<span class="material-symbols-outlined text-headline-lg text-on-surface-variant group-hover:scale-110 transition-transform">male</span>
<span class="font-label-lg text-label-lg mt-sm">Male</span>
</div>
</label>
<label class="group cursor-pointer">
<input class="hidden peer" name="gender" type="radio" value="female"/>
<div class="flex flex-col items-center justify-center p-md bg-surface-container-low rounded-lg border-2 border-transparent peer-checked:border-primary peer-checked:bg-primary-fixed transition-all duration-200">
<span class="material-symbols-outlined text-headline-lg text-on-surface-variant group-hover:scale-110 transition-transform">female</span>
<span class="font-label-lg text-label-lg mt-sm">Female</span>
</div>
</label>
<label class="group cursor-pointer">
<input class="hidden peer" name="gender" type="radio" value="other"/>
<div class="flex flex-col items-center justify-center p-md bg-surface-container-low rounded-lg border-2 border-transparent peer-checked:border-primary peer-checked:bg-primary-fixed transition-all duration-200">
<span class="material-symbols-outlined text-headline-lg text-on-surface-variant group-hover:scale-110 transition-transform">diversity_3</span>
<span class="font-label-lg text-label-lg mt-sm">Other</span>
</div>
</label>
</div>
</fieldset>
<!-- Age Selection Slider -->
<section>
<div class="flex justify-between items-center mb-md">
<h3 class="font-title-lg text-title-lg">Age</h3>
<div class="bg-primary-container text-on-primary-container font-headline-md text-headline-md-mobile px-md py-xs rounded-full" id="age-display">
                        28
                    </div>
</div>
<div class="relative py-lg">
<input class="w-full h-2 bg-surface-container-highest rounded-lg appearance-none cursor-pointer" id="age-slider" max="100" min="13" oninput="document.getElementById('age-display').innerText = this.value" type="range" value="28"/>
<div class="flex justify-between mt-sm text-on-surface-variant font-label-sm text-label-sm">
<span>13</span>
<span>100</span>
</div>
</div>
</section>
<!-- Height and Weight Grid -->
<div class="grid grid-cols-1 md:grid-cols-2 gap-lg">
<!-- Height Card -->
<div class="bg-surface-container-lowest p-lg rounded-lg border border-surface-variant shadow-sm hover:shadow-md transition-shadow">
<div class="flex items-center gap-sm mb-md">
<span class="material-symbols-outlined text-primary">height</span>
<h3 class="font-title-md text-title-md">Height</h3>
</div>
<div class="flex items-baseline gap-xs">
<input class="w-full bg-transparent border-b-2 border-surface-variant focus:border-primary outline-none font-headline-lg text-headline-lg py-sm px-0 appearance-none" placeholder="175" type="number"/>
<span class="font-title-md text-title-md text-on-surface-variant">cm</span>
</div>
</div>
<!-- Weight Card -->
<div class="bg-surface-container-lowest p-lg rounded-lg border border-surface-variant shadow-sm hover:shadow-md transition-shadow">
<div class="flex items-center gap-sm mb-md">
<span class="material-symbols-outlined text-primary">fitness_center</span>
<h3 class="font-title-md text-title-md">Weight</h3>
</div>
<div class="flex items-baseline gap-xs">
<input class="w-full bg-transparent border-b-2 border-surface-variant focus:border-primary outline-none font-headline-lg text-headline-lg py-sm px-0 appearance-none" placeholder="70" type="number"/>
<span class="font-title-md text-title-md text-on-surface-variant">kg</span>
</div>
</div>
</div>
</div>
</main>
<!-- Bottom Action Area -->
<div class="fixed bottom-0 left-0 w-full bg-surface-container/80 backdrop-blur-md px-margin-mobile py-lg pb-safe z-50 flex items-center justify-between border-t border-surface-variant/20">
<button class="px-lg py-md text-primary font-title-md text-title-md hover:bg-surface-variant/30 rounded-full transition-colors duration-200">
            Skip
        </button>
<button class="bg-primary-container text-on-primary-container px-xl py-md rounded-full shadow-lg hover:shadow-xl active:scale-95 transition-all duration-200 font-title-lg text-title-lg flex items-center gap-sm">
            Next
            <span class="material-symbols-outlined">arrow_forward</span>
</button>
</div>
<!-- Background Decorative Elements -->
<div class="fixed top-0 left-0 w-full h-full pointer-events-none -z-10 overflow-hidden">
<div class="absolute -top-1/4 -right-1/4 w-[500px] h-[500px] bg-primary-fixed/20 blur-[100px] rounded-full"></div>
<div class="absolute bottom-0 -left-1/4 w-[400px] h-[400px] bg-secondary-fixed/10 blur-[80px] rounded-full"></div>
</div>
<script>
        // Micro-interactions for form selection
        document.querySelectorAll('input[type="radio"]').forEach(radio => {
            radio.addEventListener('change', (e) => {
                // Potential for adding haptic feedback or local storage saving
                console.log('Selected:', e.target.value);
            });
        });

        // Initialize progress bar width just for visual flair
        window.addEventListener('load', () => {
            const bar = document.querySelector('.bg-primary-container.w-1\\/5');
            bar.classList.add('w-1/5');
        });
    </script>
</body></html>

<!-- 引导页 - 基础信息 -->
<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>AI Smart Recipe - Ingredient Confirmation</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<script id="tailwind-config">
        tailwind.config = {
            darkMode: "class",
            theme: {
                extend: {
                    "colors": {
                        "surface-container": "#eeeeed",
                        "surface-container-low": "#f4f3f2",
                        "inverse-surface": "#2f3130",
                        "outline-variant": "#e0c0b2",
                        "surface-variant": "#e3e2e1",
                        "inverse-on-surface": "#f1f0f0",
                        "secondary": "#006e1c",
                        "error": "#ba1a1a",
                        "tertiary-fixed": "#ffddb4",
                        "error-container": "#ffdad6",
                        "on-primary": "#ffffff",
                        "primary": "#a14000",
                        "inverse-primary": "#ffb694",
                        "surface-container-high": "#e9e8e7",
                        "on-secondary-fixed-variant": "#005313",
                        "on-primary-fixed": "#351000",
                        "tertiary-fixed-dim": "#ffb954",
                        "primary-fixed-dim": "#ffb694",
                        "surface-container-lowest": "#ffffff",
                        "on-secondary-container": "#00731e",
                        "secondary-fixed": "#94f990",
                        "surface-dim": "#dadad9",
                        "primary-container": "#f26d21",
                        "surface-container-highest": "#e3e2e1",
                        "primary-fixed": "#ffdbcc",
                        "on-secondary": "#ffffff",
                        "on-primary-container": "#521d00",
                        "surface": "#faf9f8",
                        "on-surface-variant": "#584238",
                        "on-tertiary": "#ffffff",
                        "on-error": "#ffffff",
                        "secondary-fixed-dim": "#78dc77",
                        "on-tertiary-fixed": "#291800",
                        "secondary-container": "#91f78e",
                        "surface-tint": "#a14000",
                        "tertiary-container": "#c8881f",
                        "on-primary-fixed-variant": "#7b2f00",
                        "background": "#faf9f8",
                        "outline": "#8c7166",
                        "on-error-container": "#93000a",
                        "on-tertiary-fixed-variant": "#633f00",
                        "on-secondary-fixed": "#002204",
                        "on-tertiary-container": "#422800",
                        "surface-bright": "#faf9f8",
                        "on-surface": "#1a1c1c",
                        "tertiary": "#835500",
                        "on-background": "#1a1c1c"
                    },
                    "borderRadius": {
                        "DEFAULT": "1rem",
                        "lg": "2rem",
                        "xl": "3rem",
                        "full": "9999px"
                    },
                    "spacing": {
                        "xl": "32px",
                        "lg": "24px",
                        "margin-desktop": "32px",
                        "baseline": "4px",
                        "gutter": "16px",
                        "md": "16px",
                        "xs": "4px",
                        "margin-tablet": "24px",
                        "margin-mobile": "16px",
                        "sm": "8px"
                    },
                    "fontFamily": {
                        "headline-lg": ["Inter"],
                        "display-lg": ["Inter"],
                        "label-sm": ["Inter"],
                        "body-md": ["Inter"],
                        "title-md": ["Inter"],
                        "headline-md": ["Inter"],
                        "label-lg": ["Inter"],
                        "headline-lg-mobile": ["Inter"],
                        "title-lg": ["Inter"],
                        "body-lg": ["Inter"]
                    },
                    "fontSize": {
                        "headline-lg": ["32px", {"lineHeight": "40px", "fontWeight": "600"}],
                        "display-lg": ["57px", {"lineHeight": "64px", "letterSpacing": "-0.25px", "fontWeight": "700"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "letterSpacing": "0.5px", "fontWeight": "500"}],
                        "body-md": ["14px", {"lineHeight": "20px", "letterSpacing": "0.25px", "fontWeight": "400"}],
                        "title-md": ["16px", {"lineHeight": "24px", "letterSpacing": "0.15px", "fontWeight": "500"}],
                        "headline-md": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                        "label-lg": ["14px", {"lineHeight": "20px", "letterSpacing": "0.1px", "fontWeight": "500"}],
                        "headline-lg-mobile": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                        "title-lg": ["22px", {"lineHeight": "28px", "fontWeight": "500"}],
                        "body-lg": ["16px", {"lineHeight": "24px", "letterSpacing": "0.5px", "fontWeight": "400"}]
                    }
                }
            }
        }
    </script>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        .scanner-line {
            animation: scan 3s ease-in-out infinite;
        }
        @keyframes scan {
            0%, 100% { top: 10%; }
            50% { top: 90%; }
        }
        .viewfinder-corner {
            width: 32px;
            height: 32px;
            border-color: #f26d21;
        }
    </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
  </head>
<body class="bg-background text-on-background font-body-md overflow-x-hidden">
<!-- Top Navigation (Shell suppressed for Task-Focused flow) -->
<header class="fixed top-0 left-0 w-full flex justify-between items-center px-margin-mobile h-16 z-50 bg-transparent">
<button class="w-10 h-10 flex items-center justify-center rounded-full bg-surface/40 backdrop-blur-md text-on-surface hover:bg-surface-variant transition-colors">
<span class="material-symbols-outlined">close</span>
</button>
<div class="px-4 py-1 rounded-full bg-surface/40 backdrop-blur-md text-on-surface font-label-lg text-label-lg flex items-center gap-2">
<span class="w-2 h-2 rounded-full bg-secondary animate-pulse"></span>
            AI Scanner Active
        </div>
<button class="w-10 h-10 flex items-center justify-center rounded-full bg-surface/40 backdrop-blur-md text-on-surface">
<span class="material-symbols-outlined">flash_on</span>
</button>
</header>
<main class="flex flex-col h-screen">
<!-- Top Half: Camera Viewfinder -->
<section class="relative h-[397px] w-full overflow-hidden">
<img alt="Kitchen countertop with ingredients" class="w-full h-full object-cover" data-alt="A top-down realistic view of a clean wooden kitchen countertop with various fresh ingredients like tomatoes, eggs, broccoli, and chicken breast arranged organically. The lighting is bright and diffused, mimicking a serene morning kitchen environment. The visual style is high-end food photography with soft shadows and a professional, minimalist aesthetic using warm, natural tones." src="https://lh3.googleusercontent.com/aida-public/AB6AXuDnZDRQLtKHpsIJyVTmeEm8CbCncBmWiE5dvCt_dA5TxJqPDs7b6nCbnepXQz4sfFdB9hQi7Mfz_Ddu8vfVftfJhey5znXXGIfxnzDlljC4Lxxe5H0Ei0u70EwGSjlxj_6O-PbF0ibKD2dZvMA_KfrA6g-HITKwptroA2DcshRULa0tuK0N32C7o-DSkjAwKHKN1DjUMJfNzbtNsKsXU7kHTExODy8KlefogGIE0HI1VwTFQnczH_Z_Zz_5p95zkSJXNCfQe2-q0Y73"/>
<!-- Viewfinder Overlay -->
<div class="absolute inset-0 pointer-events-none flex items-center justify-center">
<div class="relative w-64 h-64">
<!-- Corners -->
<div class="absolute top-0 left-0 viewfinder-corner border-t-4 border-l-4 rounded-tl-lg"></div>
<div class="absolute top-0 right-0 viewfinder-corner border-t-4 border-r-4 rounded-tr-lg"></div>
<div class="absolute bottom-0 left-0 viewfinder-corner border-b-4 border-l-4 rounded-bl-lg"></div>
<div class="absolute bottom-0 right-0 viewfinder-corner border-b-4 border-r-4 rounded-br-lg"></div>
<!-- Scanner Line -->
<div class="scanner-line absolute left-0 w-full h-0.5 bg-primary-container shadow-[0_0_15px_#f26d21]"></div>
</div>
</div>
<!-- AI Detection Labels (Simulated) -->
<div class="absolute top-1/4 left-1/3 px-3 py-1 bg-primary-container/90 text-on-primary-container rounded-full text-label-sm font-label-sm backdrop-blur-sm">
                Chicken Breast 98%
            </div>
<div class="absolute bottom-1/4 right-1/4 px-3 py-1 bg-secondary/90 text-on-secondary rounded-full text-label-sm font-label-sm backdrop-blur-sm">
                Broccoli 94%
            </div>
</section>
<!-- Bottom Half: Recognized Ingredients -->
<section class="flex-1 bg-surface-container-lowest rounded-t-xl -mt-6 relative z-10 px-margin-mobile pt-lg pb-xl flex flex-col shadow-xl">
<div class="w-12 h-1 bg-surface-variant rounded-full mx-auto mb-lg"></div>
<div class="mb-lg">
<h1 class="font-headline-md text-headline-md-mobile text-on-surface mb-xs">Confirm Ingredients</h1>
<p class="font-body-md text-on-surface-variant">The AI identified 4 items. Tap to edit or add more.</p>
</div>
<div class="flex-1">
<div class="flex flex-wrap gap-sm">
<!-- Tomato -->
<div class="inline-flex items-center gap-xs pl-md pr-sm py-sm bg-surface-container-high rounded-full border border-outline-variant hover:bg-surface-variant transition-colors group">
<span class="font-label-lg text-label-lg text-on-surface">Tomato</span>
<button class="w-6 h-6 flex items-center justify-center rounded-full text-on-surface-variant hover:bg-error/10 hover:text-error transition-all">
<span class="material-symbols-outlined text-[18px]">close</span>
</button>
</div>
<!-- Egg -->
<div class="inline-flex items-center gap-xs pl-md pr-sm py-sm bg-surface-container-high rounded-full border border-outline-variant hover:bg-surface-variant transition-colors group">
<span class="font-label-lg text-label-lg text-on-surface">Egg</span>
<button class="w-6 h-6 flex items-center justify-center rounded-full text-on-surface-variant hover:bg-error/10 hover:text-error transition-all">
<span class="material-symbols-outlined text-[18px]">close</span>
</button>
</div>
<!-- Broccoli -->
<div class="inline-flex items-center gap-xs pl-md pr-sm py-sm bg-surface-container-high rounded-full border border-outline-variant hover:bg-surface-variant transition-colors group">
<span class="font-label-lg text-label-lg text-on-surface">Broccoli</span>
<button class="w-6 h-6 flex items-center justify-center rounded-full text-on-surface-variant hover:bg-error/10 hover:text-error transition-all">
<span class="material-symbols-outlined text-[18px]">close</span>
</button>
</div>
<!-- Chicken Breast -->
<div class="inline-flex items-center gap-xs pl-md pr-sm py-sm bg-surface-container-high rounded-full border border-outline-variant hover:bg-surface-variant transition-colors group">
<span class="font-label-lg text-label-lg text-on-surface">Chicken Breast</span>
<button class="w-6 h-6 flex items-center justify-center rounded-full text-on-surface-variant hover:bg-error/10 hover:text-error transition-all">
<span class="material-symbols-outlined text-[18px]">close</span>
</button>
</div>
<!-- Add Manual -->
<button class="inline-flex items-center gap-xs px-md py-sm bg-secondary-container text-on-secondary-container rounded-full hover:bg-secondary-fixed-dim transition-all active:scale-95">
<span class="material-symbols-outlined text-[20px]">add</span>
<span class="font-label-lg text-label-lg">Add Ingredient</span>
</button>
</div>
<!-- Suggestions Bento Grid -->
<div class="mt-xl">
<h2 class="font-title-md text-title-md text-on-surface mb-md">Frequently Paired</h2>
<div class="grid grid-cols-2 gap-md">
<div class="bg-surface-container-low p-md rounded-lg flex items-center justify-between group hover:bg-secondary/5 transition-all cursor-pointer">
<div class="flex items-center gap-sm">
<span class="material-symbols-outlined text-secondary">cooking</span>
<span class="font-label-lg text-on-surface">Garlic</span>
</div>
<span class="material-symbols-outlined text-outline group-hover:text-secondary transition-colors">add_circle</span>
</div>
<div class="bg-surface-container-low p-md rounded-lg flex items-center justify-between group hover:bg-secondary/5 transition-all cursor-pointer">
<div class="flex items-center gap-sm">
<span class="material-symbols-outlined text-secondary">oil_barrel</span>
<span class="font-label-lg text-on-surface">Olive Oil</span>
</div>
<span class="material-symbols-outlined text-outline group-hover:text-secondary transition-colors">add_circle</span>
</div>
</div>
</div>
</div>
<!-- Primary Action Button -->
<div class="mt-xl pt-md">
<button class="w-full h-14 bg-primary-container text-on-primary-container rounded-full font-title-lg text-title-lg shadow-lg hover:shadow-xl hover:scale-[1.02] active:scale-95 transition-all flex items-center justify-center gap-sm">
<span class="material-symbols-outlined" data-weight="fill">auto_awesome</span>
                    Confirm &amp; Recommend
                </button>
<p class="text-center mt-md text-label-sm font-label-sm text-on-surface-variant">
                    Personalizing recipes based on your taste profile...
                </p>
</div>
</section>
</main>
<!-- FAB Suppression (Per Rule: Focus Task Page) -->
<script>
        // Simple Interaction Logic
        document.querySelectorAll('.inline-flex.group').forEach(tag => {
            tag.querySelector('button').addEventListener('click', () => {
                tag.style.opacity = '0';
                tag.style.transform = 'scale(0.8)';
                setTimeout(() => tag.remove(), 200);
            });
        });

        // Add visual feedback to pairing items
        document.querySelectorAll('.bg-surface-container-low').forEach(item => {
            item.addEventListener('click', function() {
                const icon = this.querySelector('.material-symbols-outlined:last-child');
                icon.innerText = 'check_circle';
                icon.classList.add('text-secondary');
                this.classList.add('bg-secondary/10');
                setTimeout(() => {
                    this.style.opacity = '0';
                    setTimeout(() => this.remove(), 300);
                }, 500);
            });
        });
    </script>
</body></html>

<!-- 拍照识食材 - 结果确认 -->
<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0, viewport-fit=cover" name="viewport"/>
<title>Honey Glazed Salmon - Detail</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@100..900&amp;display=swap" rel="stylesheet"/>
<script id="tailwind-config">
        tailwind.config = {
            darkMode: "class",
            theme: {
                extend: {
                    "colors": {
                        "surface-container": "#eeeeed",
                        "surface-container-low": "#f4f3f2",
                        "inverse-surface": "#2f3130",
                        "outline-variant": "#e0c0b2",
                        "surface-variant": "#e3e2e1",
                        "inverse-on-surface": "#f1f0f0",
                        "secondary": "#006e1c",
                        "error": "#ba1a1a",
                        "tertiary-fixed": "#ffddb4",
                        "error-container": "#ffdad6",
                        "on-primary": "#ffffff",
                        "primary": "#a14000",
                        "inverse-primary": "#ffb694",
                        "surface-container-high": "#e9e8e7",
                        "on-secondary-fixed-variant": "#005313",
                        "on-primary-fixed": "#351000",
                        "tertiary-fixed-dim": "#ffb694",
                        "primary-fixed-dim": "#ffb694",
                        "surface-container-lowest": "#ffffff",
                        "on-secondary-container": "#00731e",
                        "secondary-fixed": "#94f990",
                        "surface-dim": "#dadad9",
                        "primary-container": "#f26d21",
                        "surface-container-highest": "#e3e2e1",
                        "primary-fixed": "#ffdbcc",
                        "on-secondary": "#ffffff",
                        "on-primary-container": "#521d00",
                        "surface": "#faf9f8",
                        "on-surface-variant": "#584238",
                        "on-tertiary": "#ffffff",
                        "on-error": "#ffffff",
                        "secondary-fixed-dim": "#78dc77",
                        "on-tertiary-fixed": "#291800",
                        "secondary-container": "#91f78e",
                        "surface-tint": "#a14000",
                        "tertiary-container": "#c8881f",
                        "on-primary-fixed-variant": "#7b2f00",
                        "background": "#faf9f8",
                        "outline": "#8c7166",
                        "on-error-container": "#93000a",
                        "on-tertiary-fixed-variant": "#633f00",
                        "on-secondary-fixed": "#002204",
                        "on-tertiary-container": "#422800",
                        "surface-bright": "#faf9f8",
                        "on-surface": "#1a1c1c",
                        "tertiary": "#835500",
                        "on-background": "#1a1c1c"
                    },
                    "borderRadius": {
                        "DEFAULT": "1rem",
                        "lg": "2rem",
                        "xl": "3rem",
                        "full": "9999px"
                    },
                    "spacing": {
                        "xl": "32px",
                        "lg": "24px",
                        "margin-desktop": "32px",
                        "baseline": "4px",
                        "gutter": "16px",
                        "md": "16px",
                        "xs": "4px",
                        "margin-tablet": "24px",
                        "margin-mobile": "16px",
                        "sm": "8px"
                    },
                    "fontFamily": {
                        "headline-lg": ["Inter"],
                        "display-lg": ["Inter"],
                        "label-sm": ["Inter"],
                        "body-md": ["Inter"],
                        "title-md": ["Inter"],
                        "headline-md": ["Inter"],
                        "label-lg": ["Inter"],
                        "headline-lg-mobile": ["Inter"],
                        "title-lg": ["Inter"],
                        "body-lg": ["Inter"]
                    },
                    "fontSize": {
                        "headline-lg": ["32px", {"lineHeight": "40px", "fontWeight": "600"}],
                        "display-lg": ["57px", {"lineHeight": "64px", "letterSpacing": "-0.25px", "fontWeight": "700"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "letterSpacing": "0.5px", "fontWeight": "500"}],
                        "body-md": ["14px", {"lineHeight": "20px", "letterSpacing": "0.25px", "fontWeight": "400"}],
                        "title-md": ["16px", {"lineHeight": "24px", "letterSpacing": "0.15px", "fontWeight": "500"}],
                        "headline-md": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                        "label-lg": ["14px", {"lineHeight": "20px", "letterSpacing": "0.1px", "fontWeight": "500"}],
                        "headline-lg-mobile": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                        "title-lg": ["22px", {"lineHeight": "28px", "fontWeight": "500"}],
                        "body-lg": ["16px", {"lineHeight": "24px", "letterSpacing": "0.5px", "fontWeight": "400"}]
                    }
                }
            }
        }
    </script>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
            display: inline-block;
            vertical-align: middle;
        }
        .step-card {
            transition: transform 0.2s ease, box-shadow 0.2s ease;
        }
        .step-card:hover {
            transform: translateY(-2px);
        }
        .donut-segment {
            transition: stroke-dasharray 0.5s ease;
        }
    </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
  </head>
<body class="bg-background text-on-background font-body-lg min-h-screen pb-32">
<!-- Top AppBar - Following JSON Structure -->
<header class="fixed top-0 left-0 w-full z-50 flex justify-between items-center bg-surface dark:bg-on-surface px-margin-mobile h-16 transition-colors duration-200">
<div class="flex items-center gap-3">
<button class="p-2 rounded-full hover:bg-surface-variant/50 transition-colors">
<span class="material-symbols-outlined text-primary">arrow_back</span>
</button>
<span class="font-headline-md text-headline-md-mobile font-semibold text-primary">AI Smart Recipe</span>
</div>
<div class="flex items-center gap-2">
<span class="material-symbols-outlined text-primary p-2">calendar_today</span>
<div class="w-10 h-10 rounded-full overflow-hidden border border-outline-variant">
<img alt="User Profile" class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida-public/AB6AXuBbSVGuu2in-v5LbpRn72MaYyZL6CVF1DIbxFhluPDODc9ivlKFR_U2x6SUGDLZchBJRGP-5VhZkp6_bKw0trFGAtSRH_055qJxy4HoZn6FbEsPdWEfKnEW-l9tN5H2T0y6CZHqzXtmeWCD5dX99GHlIpcIYhxI97jUop5gMrwa0uwVt1kZNpsZgreD4nSFy7ZUU-ha51AJt0baMLgGfz1To_vxnlIJ1FAEP8orXS_wn6_jqOEhMSo8tI2LXsAgW1gbMHk371xSSCGu"/>
</div>
</div>
</header>
<main class="mt-16 max-w-4xl mx-auto px-margin-mobile md:px-margin-desktop lg:mt-24">
<!-- Hero Section -->
<section class="mt-lg">
<div class="relative w-full aspect-video md:aspect-[21/9] rounded-lg overflow-hidden shadow-lg bg-surface-container-low">
<img class="w-full h-full object-cover" data-alt="A premium food photography shot of a perfectly seared Honey Glazed Salmon fillet on a minimalist white ceramic plate. The salmon has a glistening, golden-brown honey glaze and is garnished with fresh green herbs. The background is a soft, warm-toned kitchen setting with diffused morning light, emphasizing a sense of culinary serenity and health-conscious living. The overall aesthetic is clean, professional, and inviting, using a palette of warm oranges and vitality greens." src="https://lh3.googleusercontent.com/aida-public/AB6AXuAAfYVwaGPctuNn1D8EhUxzxHOw3Kr8xjQKdceOORbOgr9zYH3wHnhLAdYUpqz1ZgjtNc0-HhiKTCfFI1XyaWxIxy8hhFsrfUVySWr68UE6UXzRc7qyqiJPj8Ln_LLY0IP1_ypRK-YBT3HNlkYLO8y2YUto2CHFIsVTwfkSKIOeRY-qexfqnJKqJwJ6L192IglvcUwuFPj1davUAFdpkVuo7Qz6GDk6_TsWmIK6Yq788zF3dfYih6LK3aoVBwnJzp38HdwOaGe3n49f"/>
<div class="absolute inset-0 bg-gradient-to-t from-black/40 to-transparent"></div>
<div class="absolute bottom-md left-md text-white">
<h1 class="font-headline-lg-mobile text-headline-lg-mobile md:font-headline-lg md:text-headline-lg mb-xs">Honey Glazed Salmon</h1>
<div class="flex gap-sm">
<span class="bg-secondary text-on-secondary px-3 py-1 rounded-full text-label-sm font-label-sm flex items-center gap-1">
<span class="material-symbols-outlined text-[16px]">signal_cellular_alt</span> Easy
                        </span>
<span class="bg-primary-container text-on-primary-container px-3 py-1 rounded-full text-label-sm font-label-sm flex items-center gap-1">
<span class="material-symbols-outlined text-[16px]">schedule</span> 20min
                        </span>
</div>
</div>
</div>
</section>
<!-- Bento Layout for Stats & Nutrition -->
<section class="mt-xl grid grid-cols-1 md:grid-cols-12 gap-lg">
<!-- Nutrition Donut Chart Card -->
<div class="md:col-span-7 bg-surface-container-lowest p-lg rounded-lg border border-surface-variant flex flex-col md:flex-row items-center gap-lg">
<div class="relative w-40 h-40">
<svg class="w-full h-full -rotate-90" viewbox="0 0 36 36">
<circle cx="18" cy="18" fill="transparent" r="16" stroke="#eeeeed" stroke-width="3"></circle>
<!-- Protein: 40% (Green) -->
<circle class="donut-segment" cx="18" cy="18" fill="transparent" r="16" stroke="#006e1c" stroke-dasharray="40 100" stroke-dashoffset="0" stroke-width="3"></circle>
<!-- Fat: 35% (Orange) -->
<circle class="donut-segment" cx="18" cy="18" fill="transparent" r="16" stroke="#a14000" stroke-dasharray="35 100" stroke-dashoffset="-40" stroke-width="3"></circle>
<!-- Carbs: 25% (Amber) -->
<circle class="donut-segment" cx="18" cy="18" fill="transparent" r="16" stroke="#c8881f" stroke-dasharray="25 100" stroke-dashoffset="-75" stroke-width="3"></circle>
</svg>
<div class="absolute inset-0 flex flex-col items-center justify-center">
<span class="font-headline-md text-headline-md text-primary">420</span>
<span class="font-label-sm text-label-sm text-on-surface-variant uppercase">kcal</span>
</div>
</div>
<div class="flex-1 space-y-md w-full">
<h3 class="font-title-lg text-title-lg text-on-surface">Nutrition</h3>
<div class="grid grid-cols-1 gap-sm">
<div class="flex justify-between items-center p-sm rounded-md bg-secondary/10">
<span class="flex items-center gap-2 font-label-lg text-label-lg text-on-secondary-fixed-variant">
<span class="w-3 h-3 rounded-full bg-secondary"></span> Protein
                            </span>
<span class="font-title-md text-title-md">32g</span>
</div>
<div class="flex justify-between items-center p-sm rounded-md bg-primary/10">
<span class="flex items-center gap-2 font-label-lg text-label-lg text-on-primary-fixed-variant">
<span class="w-3 h-3 rounded-full bg-primary"></span> Fat
                            </span>
<span class="font-title-md text-title-md">18g</span>
</div>
<div class="flex justify-between items-center p-sm rounded-md bg-tertiary-container/10">
<span class="flex items-center gap-2 font-label-lg text-label-lg text-on-tertiary-fixed-variant">
<span class="w-3 h-3 rounded-full bg-tertiary-container"></span> Carbs
                            </span>
<span class="font-title-md text-title-md">12g</span>
</div>
</div>
</div>
</div>
<!-- Quick Details Info -->
<div class="md:col-span-5 grid grid-cols-2 gap-md">
<div class="bg-surface-container-lowest p-md rounded-lg border border-surface-variant flex flex-col justify-center items-center text-center">
<span class="material-symbols-outlined text-primary mb-2" style="font-size: 32px;">restaurant</span>
<span class="font-label-sm text-label-sm text-on-surface-variant uppercase tracking-wider">Servings</span>
<span class="font-headline-md text-headline-md">2 People</span>
</div>
<div class="bg-surface-container-lowest p-md rounded-lg border border-surface-variant flex flex-col justify-center items-center text-center">
<span class="material-symbols-outlined text-secondary mb-2" style="font-size: 32px;">eco</span>
<span class="font-label-sm text-label-sm text-on-surface-variant uppercase tracking-wider">Health</span>
<span class="font-headline-md text-headline-md">High Prot</span>
</div>
</div>
</section>
<!-- Ingredients Section -->
<section class="mt-xl">
<h2 class="font-headline-md text-headline-md mb-lg flex items-center gap-2">
<span class="material-symbols-outlined text-primary">shopping_basket</span> Ingredients
            </h2>
<div class="bg-surface-container-low rounded-lg p-lg">
<ul class="space-y-sm">
<li class="flex items-center justify-between p-md bg-white rounded-md border border-surface-variant">
<div class="flex items-center gap-md">
<input class="w-5 h-5 rounded text-primary focus:ring-primary border-outline" type="checkbox"/>
<span class="font-body-lg text-body-lg">Fresh Salmon Fillets</span>
</div>
<span class="font-title-md text-title-md text-primary">200g</span>
</li>
<li class="flex items-center justify-between p-md bg-white rounded-md border border-surface-variant">
<div class="flex items-center gap-md">
<input class="w-5 h-5 rounded text-primary focus:ring-primary border-outline" type="checkbox"/>
<span class="font-body-lg text-body-lg">Organic Honey</span>
</div>
<span class="font-title-md text-title-md text-primary">2 tbsp</span>
</li>
<li class="flex items-center justify-between p-md bg-white rounded-md border border-surface-variant">
<div class="flex items-center gap-md">
<input class="w-5 h-5 rounded text-primary focus:ring-primary border-outline" type="checkbox"/>
<span class="font-body-lg text-body-lg">Soy Sauce (Low Sodium)</span>
</div>
<span class="font-title-md text-title-md text-primary">1 tbsp</span>
</li>
<li class="flex items-center justify-between p-md bg-white rounded-md border border-surface-variant">
<div class="flex items-center gap-md">
<input class="w-5 h-5 rounded text-primary focus:ring-primary border-outline" type="checkbox"/>
<span class="font-body-lg text-body-lg">Minced Garlic</span>
</div>
<span class="font-title-md text-title-md text-primary">1 clove</span>
</li>
<li class="flex items-center justify-between p-md bg-white rounded-md border border-surface-variant">
<div class="flex items-center gap-md">
<input class="w-5 h-5 rounded text-primary focus:ring-primary border-outline" type="checkbox"/>
<span class="font-body-lg text-body-lg">Lemon Juice</span>
</div>
<span class="font-title-md text-title-md text-primary">1 tsp</span>
</li>
</ul>
</div>
</section>
<!-- Cooking Steps -->
<section class="mt-xl">
<h2 class="font-headline-md text-headline-md mb-lg flex items-center gap-2">
<span class="material-symbols-outlined text-primary">cooking</span> Cooking Steps
            </h2>
<div class="space-y-md">
<!-- Step 1 -->
<div class="step-card flex gap-lg bg-surface-container-lowest p-lg rounded-lg border border-surface-variant shadow-sm">
<div class="flex-shrink-0 w-12 h-12 rounded-full bg-primary text-on-primary flex items-center justify-center font-headline-md text-headline-md">1</div>
<div class="flex-1">
<h4 class="font-title-lg text-title-lg mb-xs">Prepare Glaze</h4>
<p class="font-body-lg text-body-lg text-on-surface-variant">In a small bowl, whisk together the honey, soy sauce, minced garlic, and lemon juice until the honey is fully dissolved and well combined.</p>
</div>
</div>
<!-- Step 2 -->
<div class="step-card flex gap-lg bg-surface-container-lowest p-lg rounded-lg border border-surface-variant shadow-sm">
<div class="flex-shrink-0 w-12 h-12 rounded-full bg-primary text-on-primary flex items-center justify-center font-headline-md text-headline-md">2</div>
<div class="flex-1">
<h4 class="font-title-lg text-title-lg mb-xs">Season Salmon</h4>
<p class="font-body-lg text-body-lg text-on-surface-variant">Pat the salmon fillets dry with a paper towel. Season lightly with salt and black pepper on both sides to enhance the natural flavors.</p>
</div>
</div>
<!-- Step 3 -->
<div class="step-card flex gap-lg bg-surface-container-lowest p-lg rounded-lg border border-surface-variant shadow-sm">
<div class="flex-shrink-0 w-12 h-12 rounded-full bg-primary text-on-primary flex items-center justify-center font-headline-md text-headline-md">3</div>
<div class="flex-1">
<h4 class="font-title-lg text-title-lg mb-xs">Pan-Sear</h4>
<p class="font-body-lg text-body-lg text-on-surface-variant">Heat a non-stick skillet over medium-high heat. Add a dash of olive oil. Sear the salmon skin-side up for 3-4 minutes until golden.</p>
</div>
</div>
<!-- Step 4 -->
<div class="step-card flex gap-lg bg-surface-container-lowest p-lg rounded-lg border border-surface-variant shadow-sm">
<div class="flex-shrink-0 w-12 h-12 rounded-full bg-primary text-on-primary flex items-center justify-center font-headline-md text-headline-md">4</div>
<div class="flex-1">
<h4 class="font-title-lg text-title-lg mb-xs">Glaze and Finish</h4>
<p class="font-body-lg text-body-lg text-on-surface-variant">Flip the salmon. Pour the honey glaze into the pan. Spoon the glaze over the salmon as it thickens, cooking for another 2-3 minutes until the salmon is flakey.</p>
</div>
</div>
</div>
</section>
</main>
<!-- Fixed Bottom Action Bar -->
<footer class="fixed bottom-0 left-0 w-full z-50 bg-white/80 backdrop-blur-md p-lg flex justify-center items-center border-t border-surface-variant">
<button class="max-w-md w-full bg-primary-container text-on-primary-container h-14 rounded-full font-title-lg text-title-lg shadow-lg flex items-center justify-center gap-3 transition-transform active:scale-95 duration-150" id="completeBtn">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 1;">check_circle</span>
            Mark as Completed
        </button>
</footer>
<!-- Success Modal (Hidden by Default) -->
<div class="fixed inset-0 bg-black/50 z-[100] hidden items-center justify-center p-lg" id="successOverlay">
<div class="bg-surface-container-lowest rounded-xl p-xl max-w-sm w-full text-center shadow-xl animate-scale-in">
<div class="w-20 h-20 bg-secondary-container text-on-secondary-container rounded-full flex items-center justify-center mx-auto mb-lg">
<span class="material-symbols-outlined text-[48px]">celebration</span>
</div>
<h2 class="font-headline-md text-headline-md mb-sm text-on-surface">Great Job!</h2>
<p class="font-body-lg text-body-lg text-on-surface-variant mb-xl">You've successfully completed the Honey Glazed Salmon recipe. Bon appétit!</p>
<button class="w-full bg-primary text-on-primary py-3 rounded-full font-title-md text-title-md" onclick="document.getElementById('successOverlay').classList.add('hidden')">
                Return to Dashboard
            </button>
</div>
</div>
<script>
        document.getElementById('completeBtn').addEventListener('click', function() {
            const overlay = document.getElementById('successOverlay');
            overlay.classList.remove('hidden');
            overlay.classList.add('flex');
            
            // Simple confetti effect logic could go here
            this.innerHTML = '<span class="material-symbols-outlined">verified</span> Completed';
            this.classList.replace('bg-primary-container', 'bg-secondary');
            this.classList.replace('text-on-primary-container', 'text-on-secondary');
        });

        // Add a simple scroll-reveal effect for app bar
        window.addEventListener('scroll', () => {
            const header = document.querySelector('header');
            if (window.scrollY > 20) {
                header.classList.add('shadow-md');
                header.classList.replace('bg-surface', 'bg-surface-container-lowest');
            } else {
                header.classList.remove('shadow-md');
                header.classList.replace('bg-surface-container-lowest', 'bg-surface');
            }
        });
    </script>
</body></html>

<!-- 菜谱详情页 -->
<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0, viewport-fit=cover" name="viewport"/>
<title>AI Smart Recipe Recommendation</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<script id="tailwind-config">
      tailwind.config = {
        darkMode: "class",
        theme: {
          extend: {
            "colors": {
                    "surface-container": "#eeeeed",
                    "surface-container-low": "#f4f3f2",
                    "inverse-surface": "#2f3130",
                    "outline-variant": "#e0c0b2",
                    "surface-variant": "#e3e2e1",
                    "inverse-on-surface": "#f1f0f0",
                    "secondary": "#006e1c",
                    "error": "#ba1a1a",
                    "tertiary-fixed": "#ffddb4",
                    "error-container": "#ffdad6",
                    "on-primary": "#ffffff",
                    "primary": "#a14000",
                    "inverse-primary": "#ffb694",
                    "surface-container-high": "#e9e8e7",
                    "on-secondary-fixed-variant": "#005313",
                    "on-primary-fixed": "#351000",
                    "tertiary-fixed-dim": "#ffb954",
                    "primary-fixed-dim": "#ffb694",
                    "surface-container-lowest": "#ffffff",
                    "on-secondary-container": "#00731e",
                    "secondary-fixed": "#94f990",
                    "surface-dim": "#dadad9",
                    "primary-container": "#f26d21",
                    "surface-container-highest": "#e3e2e1",
                    "primary-fixed": "#ffdbcc",
                    "on-secondary": "#ffffff",
                    "on-primary-container": "#521d00",
                    "surface": "#faf9f8",
                    "on-surface-variant": "#584238",
                    "on-tertiary": "#ffffff",
                    "on-error": "#ffffff",
                    "secondary-fixed-dim": "#78dc77",
                    "on-tertiary-fixed": "#291800",
                    "secondary-container": "#91f78e",
                    "surface-tint": "#a14000",
                    "tertiary-container": "#c8881f",
                    "on-primary-fixed-variant": "#7b2f00",
                    "background": "#faf9f8",
                    "outline": "#8c7166",
                    "on-error-container": "#93000a",
                    "on-tertiary-fixed-variant": "#633f00",
                    "on-secondary-fixed": "#002204",
                    "on-tertiary-container": "#422800",
                    "surface-bright": "#faf9f8",
                    "on-surface": "#1a1c1c",
                    "tertiary": "#835500",
                    "on-background": "#1a1c1c"
            },
            "borderRadius": {
                    "DEFAULT": "1rem",
                    "lg": "2rem",
                    "xl": "3rem",
                    "full": "9999px"
            },
            "spacing": {
                    "xl": "32px",
                    "lg": "24px",
                    "margin-desktop": "32px",
                    "baseline": "4px",
                    "gutter": "16px",
                    "md": "16px",
                    "xs": "4px",
                    "margin-tablet": "24px",
                    "margin-mobile": "16px",
                    "sm": "8px"
            },
            "fontFamily": {
                    "headline-lg": ["Inter"],
                    "display-lg": ["Inter"],
                    "label-sm": ["Inter"],
                    "body-md": ["Inter"],
                    "title-md": ["Inter"],
                    "headline-md": ["Inter"],
                    "label-lg": ["Inter"],
                    "headline-lg-mobile": ["Inter"],
                    "title-lg": ["Inter"],
                    "body-lg": ["Inter"]
            },
            "fontSize": {
                    "headline-lg": ["32px", {"lineHeight": "40px", "fontWeight": "600"}],
                    "display-lg": ["57px", {"lineHeight": "64px", "letterSpacing": "-0.25px", "fontWeight": "700"}],
                    "label-sm": ["11px", {"lineHeight": "16px", "letterSpacing": "0.5px", "fontWeight": "500"}],
                    "body-md": ["14px", {"lineHeight": "20px", "letterSpacing": "0.25px", "fontWeight": "400"}],
                    "title-md": ["16px", {"lineHeight": "24px", "letterSpacing": "0.15px", "fontWeight": "500"}],
                    "headline-md": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                    "label-lg": ["14px", {"lineHeight": "20px", "letterSpacing": "0.1px", "fontWeight": "500"}],
                    "headline-lg-mobile": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                    "title-lg": ["22px", {"lineHeight": "28px", "fontWeight": "500"}],
                    "body-lg": ["16px", {"lineHeight": "24px", "letterSpacing": "0.5px", "fontWeight": "400"}]
            }
          },
        },
      }
    </script>
<style>
        body { font-family: 'Inter', sans-serif; -webkit-tap-highlight-color: transparent; }
        .no-scrollbar::-webkit-scrollbar { display: none; }
        .no-scrollbar { -ms-overflow-style: none; scrollbar-width: none; }
        .card-ambient-shadow { box-shadow: 0 10px 30px -12px rgba(161, 64, 0, 0.15); }
    </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
  </head>
<body class="bg-background text-on-surface min-h-screen flex flex-col overflow-x-hidden">
<!-- TopAppBar -->
<header class="bg-surface dark:bg-on-surface flex justify-between items-center w-full px-margin-mobile h-16 sticky top-0 z-40">
<div class="flex items-center gap-3">
<div class="w-10 h-10 rounded-full overflow-hidden bg-surface-container">
<img alt="User profile picture" class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida-public/AB6AXuAWUbc39rIhjrp1FpvCzrXwm5yRYFVvtVmT_m9lgSLbMBjSPT_1mOWy7pJHbQqPAjI9cr5ML097G_aRddk7H8VI2pr8GHOmD2bX6LNrudJ-jccqZStfdr1DMJauf6EnGStunIvKUwGJWs2VrIJF04HC1qb7wSUyf8qxFc8KWEayYDzcZdJylOH65vaolKwGXYcclr8duxxS_1nvBvXN6n_uIp5TEdaYKv6yT_D7X5pcVT25I_UH9Gd7Y6_oWNceHGgNAj9ZTW6nUXHT"/>
</div>
<h1 class="font-headline-md text-headline-md-mobile font-semibold text-primary dark:text-primary-fixed-dim">AI Smart Recipe</h1>
</div>
<button class="w-10 h-10 flex items-center justify-center rounded-full text-on-surface-variant dark:text-surface-variant hover:bg-surface-variant/50 transition-colors duration-200">
<span class="material-symbols-outlined">calendar_today</span>
</button>
</header>
<!-- Main Content Canvas -->
<main class="flex-grow pb-32">
<!-- Hero Section -->
<section class="px-margin-mobile pt-lg pb-md">
<h2 class="font-headline-lg-mobile text-headline-lg-mobile text-on-surface tracking-tight">Today's Smart Picks</h2>
<p class="font-body-lg text-body-lg text-on-surface-variant mt-sm">Tailored suggestions for your nutritional goals.</p>
</section>
<!-- Horizontal Scrollable Cards -->
<div class="relative">
<div class="flex overflow-x-auto no-scrollbar snap-x snap-mandatory px-margin-mobile gap-lg pb-xl">
<!-- Card 1 -->
<article class="flex-shrink-0 w-[85vw] md:w-[400px] snap-center bg-surface-container-lowest rounded-lg overflow-hidden card-ambient-shadow border border-surface-variant/30">
<div class="aspect-[4/3] w-full relative">
<img alt="Quinoa Salad" class="w-full h-full object-cover" data-alt="A vibrant, close-up shot of a Quinoa Salad with fresh cucumbers, cherry tomatoes, and parsley in a ceramic bowl. The lighting is bright and airy, reflecting a serene morning kitchen atmosphere. Soft shadows and warm tones emphasize the natural vitality of the greens and reds. The aesthetic is clean, professional, and health-focused." src="https://lh3.googleusercontent.com/aida-public/AB6AXuBH7oHLNB350Kql1STmr5MndTU2E6GZXZjMBRBMfkPzso70k25Jflx2-wJC1KjA8wQO7vaVmlQjTOcFX9HvoP5lB0m49n0jaZw8xYoyvefTKKcpHap7aXyNfdSahwVQ4vJMpc2OqyGl0pLfiFuawJUKa_sUg7hBfItdpQhXaqVco0puPKmw8WD59P3GoP3VaqSgJYKJDjJPpvDjYTi5Qa6sSAhNa_XgwJWcRYjmL4LgTpUtG-espvQaTCV36H7F4FzgwrKtNbhIl8xQ"/>
<div class="absolute top-4 left-4">
<span class="bg-secondary/90 backdrop-blur-md text-on-secondary text-label-sm font-label-sm px-3 py-1 rounded-full uppercase tracking-wider">Vitality Green</span>
</div>
</div>
<div class="p-lg space-y-md">
<div class="flex justify-between items-start">
<h3 class="font-title-lg text-title-lg text-on-surface">Quinoa Salad</h3>
<button class="text-primary hover:scale-110 transition-transform">
<span class="material-symbols-outlined">favorite</span>
</button>
</div>
<div class="flex items-center gap-lg">
<div class="flex items-center gap-xs text-on-surface-variant">
<span class="material-symbols-outlined text-[18px]">local_fire_department</span>
<span class="font-label-lg text-label-lg">280kcal</span>
</div>
<div class="flex items-center gap-xs text-on-surface-variant">
<span class="material-symbols-outlined text-[18px]">speed</span>
<span class="font-label-lg text-label-lg">Easy</span>
</div>
</div>
</div>
</article>
<!-- Card 2 -->
<article class="flex-shrink-0 w-[85vw] md:w-[400px] snap-center bg-surface-container-lowest rounded-lg overflow-hidden card-ambient-shadow border border-surface-variant/30">
<div class="aspect-[4/3] w-full relative">
<img alt="Quinoa Bowl" class="w-full h-full object-cover" data-alt="A macro photograph of a colorful bowl featuring quinoa, roasted sweet potatoes, and kale, drizzled with a light lemon dressing. The scene is set on a minimalist off-white tabletop, illuminated by diffused natural sunlight creating soft, high-key highlights. The visual style is modern corporate minimalism, emphasizing freshness and stress-free meal preparation." src="https://lh3.googleusercontent.com/aida-public/AB6AXuDsewq-KuMdinOMvHOptA0qi-Gee5XRw0ueANWLjWBysE8VxHZcRegAk93YYQkSCcVKV6gsL_DS84ZG5BhQO1NFUvnjOS55RmBoohVATkTu0jNhtRwG2ELjCCenmybY5ikwnvtQc_lnCi-j8rcUXcqnEm9Fy0hdtSKAFQ4L4Yd9PBCCrl6sSiApcQHAJq_g-3QQYuKG8gYXtNTnDZNp2fV_NDuv9zimswxhd3qUVUaFGRMrw0tZF6pCK5-lHjre_cnl4Ws79-JM8f87"/>
<div class="absolute top-4 left-4">
<span class="bg-primary/90 backdrop-blur-md text-on-primary text-label-sm font-label-sm px-3 py-1 rounded-full uppercase tracking-wider">Top Choice</span>
</div>
</div>
<div class="p-lg space-y-md">
<div class="flex justify-between items-start">
<h3 class="font-title-lg text-title-lg text-on-surface">Quinoa Salad</h3>
<button class="text-on-surface-variant/40 hover:scale-110 transition-transform">
<span class="material-symbols-outlined">favorite</span>
</button>
</div>
<div class="flex items-center gap-lg">
<div class="flex items-center gap-xs text-on-surface-variant">
<span class="material-symbols-outlined text-[18px]">local_fire_department</span>
<span class="font-label-lg text-label-lg">280kcal</span>
</div>
<div class="flex items-center gap-xs text-on-surface-variant">
<span class="material-symbols-outlined text-[18px]">speed</span>
<span class="font-label-lg text-label-lg">Easy</span>
</div>
</div>
</div>
</article>
<!-- Card 3 -->
<article class="flex-shrink-0 w-[85vw] md:w-[400px] snap-center bg-surface-container-lowest rounded-lg overflow-hidden card-ambient-shadow border border-surface-variant/30">
<div class="aspect-[4/3] w-full relative">
<img alt="Artisan Quinoa" class="w-full h-full object-cover" data-alt="An elegant food presentation of a quinoa salad served on a high-end minimalist ceramic plate. The background is a blurred soft-white kitchen island, suggesting a calm and serene home environment. The lighting is warm and inviting, like a golden hour glow, making the ingredients pop with vibrant greens and oranges. The overall mood is sophisticated culinary serenity." src="https://lh3.googleusercontent.com/aida-public/AB6AXuDNSmKiBU1iCT3kcpRSW84J1lcFnSBPl7BicrdCSlzYGR13m3xYyjAQ-EPBL-BzxCUF-X4YsbmzHmDn1ETPbOM5QB_J4hyo9loHJh8KwLqYMCvHP31HwjLr_dZabzc8OL3VVYIb0tKL2OuchEH4jeyG2N-xtoV69AAbitmP9nvjEPWy7jxKc_UNwHaphr14EsvVVHvoIPcw-U-sicYAcU71xAV1PrQOsnA8Aw-8uLa60Y-VMpGPiwMIyx0h6mVsn_0DHvjmSt3oFF1H"/>
<div class="absolute top-4 left-4">
<span class="bg-tertiary/90 backdrop-blur-md text-on-tertiary text-label-sm font-label-sm px-3 py-1 rounded-full uppercase tracking-wider">Chef's Special</span>
</div>
</div>
<div class="p-lg space-y-md">
<div class="flex justify-between items-start">
<h3 class="font-title-lg text-title-lg text-on-surface">Quinoa Salad</h3>
<button class="text-on-surface-variant/40 hover:scale-110 transition-transform">
<span class="material-symbols-outlined">favorite</span>
</button>
</div>
<div class="flex items-center gap-lg">
<div class="flex items-center gap-xs text-on-surface-variant">
<span class="material-symbols-outlined text-[18px]">local_fire_department</span>
<span class="font-label-lg text-label-lg">280kcal</span>
</div>
<div class="flex items-center gap-xs text-on-surface-variant">
<span class="material-symbols-outlined text-[18px]">speed</span>
<span class="font-label-lg text-label-lg">Easy</span>
</div>
</div>
</div>
</article>
</div>
</div>
<!-- Action Button Section -->
<div class="px-margin-mobile flex justify-center mt-lg">
<button class="flex items-center gap-2 bg-primary-container text-on-primary-container px-lg py-md rounded-full font-label-lg text-label-lg shadow-lg active:scale-95 transition-all duration-200">
<span class="material-symbols-outlined">refresh</span>
<span>Refresh / Change batch</span>
</button>
</div>
</main>
<!-- FAB (Contextual AI Assistant) -->
<button class="fixed bottom-24 right-6 w-14 h-14 bg-primary-container text-on-primary-container rounded-lg shadow-xl flex items-center justify-center hover:scale-105 active:scale-90 transition-transform duration-150 z-50">
<span class="material-symbols-outlined text-[28px]">smart_toy</span>
</button>
<!-- BottomNavBar -->
<nav class="fixed bottom-0 left-0 w-full flex justify-around items-center px-4 py-3 pb-safe bg-surface-container/80 backdrop-blur-md dark:bg-surface-container-highest/80 z-50 rounded-t-xl shadow-lg">
<!-- Home (Active) -->
<a class="flex flex-col items-center justify-center bg-primary-container text-on-primary-container dark:bg-primary-fixed-dim dark:text-on-primary-fixed rounded-full px-5 py-1 scale-95 active:scale-90 transition-transform duration-150" href="#">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 1;">home</span>
<span class="font-label-lg text-label-lg">Home</span>
</a>
<!-- History -->
<a class="flex flex-col items-center justify-center text-on-surface-variant dark:text-surface-variant p-2 hover:bg-surface-variant dark:hover:bg-inverse-surface rounded-xl transition-all duration-150" href="#">
<span class="material-symbols-outlined">history</span>
<span class="font-label-lg text-label-lg">History</span>
</a>
<!-- Settings -->
<a class="flex flex-col items-center justify-center text-on-surface-variant dark:text-surface-variant p-2 hover:bg-surface-variant dark:hover:bg-inverse-surface rounded-xl transition-all duration-150" href="#">
<span class="material-symbols-outlined">settings</span>
<span class="font-label-lg text-label-lg">Settings</span>
</a>
</nav>
<script>
        // Micro-interaction: Smoothly handle the refresh button click
        document.querySelector('button:has(span:contains("refresh"))')?.addEventListener('click', function() {
            const btn = this;
            const icon = btn.querySelector('.material-symbols-outlined');
            icon.style.transition = 'transform 0.5s ease-in-out';
            icon.style.transform = 'rotate(360deg)';
            
            // Add a temporary loading state
            const originalContent = btn.innerHTML;
            btn.innerHTML = '<span class="material-symbols-outlined animate-spin">sync</span><span>Thinking...</span>';
            
            setTimeout(() => {
                btn.innerHTML = originalContent;
                const newIcon = btn.querySelector('.material-symbols-outlined');
                newIcon.style.transform = 'rotate(0deg)';
                
                // Visual feedback of card update
                document.querySelectorAll('article').forEach(card => {
                    card.style.opacity = '0.5';
                    card.style.transform = 'scale(0.98)';
                    setTimeout(() => {
                        card.style.opacity = '1';
                        card.style.transform = 'scale(1)';
                    }, 200);
                });
            }, 1000);
        });

        // Simple helper for the pseudo-selector :contains which isn't native
        window.addEventListener('DOMContentLoaded', () => {
            const refreshBtn = Array.from(document.querySelectorAll('button')).find(b => b.textContent.includes('Refresh'));
            if(refreshBtn) {
                refreshBtn.addEventListener('click', function() {
                   // Refresh logic here
                });
            }
        });
    </script>
</body></html>

<!-- 智能推荐页 -->
<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>AI Smart Recipe - Meal History</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<script id="tailwind-config">
        tailwind.config = {
            darkMode: "class",
            theme: {
                extend: {
                    "colors": {
                        "surface-container": "#eeeeed",
                        "surface-container-low": "#f4f3f2",
                        "inverse-surface": "#2f3130",
                        "outline-variant": "#e0c0b2",
                        "surface-variant": "#e3e2e1",
                        "inverse-on-surface": "#f1f0f0",
                        "secondary": "#006e1c",
                        "error": "#ba1a1a",
                        "tertiary-fixed": "#ffddb4",
                        "error-container": "#ffdad6",
                        "on-primary": "#ffffff",
                        "primary": "#a14000",
                        "inverse-primary": "#ffb694",
                        "surface-container-high": "#e9e8e7",
                        "on-secondary-fixed-variant": "#005313",
                        "on-primary-fixed": "#351000",
                        "tertiary-fixed-dim": "#ffb954",
                        "primary-fixed-dim": "#ffb694",
                        "surface-container-lowest": "#ffffff",
                        "on-secondary-container": "#00731e",
                        "secondary-fixed": "#94f990",
                        "surface-dim": "#dadad9",
                        "primary-container": "#f26d21",
                        "surface-container-highest": "#e3e2e1",
                        "primary-fixed": "#ffdbcc",
                        "on-secondary": "#ffffff",
                        "on-primary-container": "#521d00",
                        "surface": "#faf9f8",
                        "on-surface-variant": "#584238",
                        "on-tertiary": "#ffffff",
                        "on-error": "#ffffff",
                        "secondary-fixed-dim": "#78dc77",
                        "on-tertiary-fixed": "#291800",
                        "secondary-container": "#91f78e",
                        "surface-tint": "#a14000",
                        "tertiary-container": "#c8881f",
                        "on-primary-fixed-variant": "#7b2f00",
                        "background": "#faf9f8",
                        "outline": "#8c7166",
                        "on-error-container": "#93000a",
                        "on-tertiary-fixed-variant": "#633f00",
                        "on-secondary-fixed": "#002204",
                        "on-tertiary-container": "#422800",
                        "surface-bright": "#faf9f8",
                        "on-surface": "#1a1c1c",
                        "tertiary": "#835500",
                        "on-background": "#1a1c1c"
                    },
                    "borderRadius": {
                        "DEFAULT": "1rem",
                        "lg": "2rem",
                        "xl": "3rem",
                        "full": "9999px"
                    },
                    "spacing": {
                        "xl": "32px",
                        "lg": "24px",
                        "margin-desktop": "32px",
                        "baseline": "4px",
                        "gutter": "16px",
                        "md": "16px",
                        "xs": "4px",
                        "margin-tablet": "24px",
                        "margin-mobile": "16px",
                        "sm": "8px"
                    },
                    "fontFamily": {
                        "headline-lg": ["Inter"],
                        "display-lg": ["Inter"],
                        "label-sm": ["Inter"],
                        "body-md": ["Inter"],
                        "title-md": ["Inter"],
                        "headline-md": ["Inter"],
                        "label-lg": ["Inter"],
                        "headline-lg-mobile": ["Inter"],
                        "title-lg": ["Inter"],
                        "body-lg": ["Inter"]
                    },
                    "fontSize": {
                        "headline-lg": ["32px", {"lineHeight": "40px", "fontWeight": "600"}],
                        "display-lg": ["57px", {"lineHeight": "64px", "letterSpacing": "-0.25px", "fontWeight": "700"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "letterSpacing": "0.5px", "fontWeight": "500"}],
                        "body-md": ["14px", {"lineHeight": "20px", "letterSpacing": "0.25px", "fontWeight": "400"}],
                        "title-md": ["16px", {"lineHeight": "24px", "letterSpacing": "0.15px", "fontWeight": "500"}],
                        "headline-md": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                        "label-lg": ["14px", {"lineHeight": "20px", "letterSpacing": "0.1px", "fontWeight": "500"}],
                        "headline-lg-mobile": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                        "title-lg": ["22px", {"lineHeight": "28px", "fontWeight": "500"}],
                        "body-lg": ["16px", {"lineHeight": "24px", "letterSpacing": "0.5px", "fontWeight": "400"}]
                    }
                },
            },
        }
    </script>
<style>
        body { font-family: 'Inter', sans-serif; }
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
            display: inline-block;
            vertical-align: middle;
        }
        .chart-container {
            position: relative;
            height: 180px;
            width: 100%;
        }
        .expandable-content {
            max-height: 0;
            overflow: hidden;
            transition: max-height 0.3s ease-out;
        }
        .expanded .expandable-content {
            max-height: 500px;
        }
        .expanded .chevron {
            transform: rotate(180deg);
        }
    </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
  </head>
<body class="bg-surface text-on-surface min-h-screen pb-32">
<!-- TopAppBar -->
<header class="bg-surface dark:bg-on-surface flex justify-between items-center w-full px-margin-mobile h-16 fixed top-0 z-40">
<div class="flex items-center gap-3">
<div class="w-8 h-8 rounded-full overflow-hidden bg-primary-container/20 flex items-center justify-center">
<img alt="User profile picture" class="w-full h-full object-cover" data-alt="A clean, professional headshot of a person with a friendly expression. The lighting is bright and airy, reflecting a modern corporate aesthetic. The background is a soft, out-of-focus interior with neutral off-white tones, maintaining the culinary serenity and minimalist brand identity of the app." src="https://lh3.googleusercontent.com/aida-public/AB6AXuCVFqj3KAeHEPQwMKXJ9D8bA4sdWWTbgKBLucMK8JF4JDw0Ydro_Fw0e3W8TBzqQ1HfY7MCa2towTziR-LQ0TAf3uct-QZwHLqwEWSt2CsH8f9rg2hZkn13PXx9uGxz2yy6vHQLnetsdBp55tsCSPtDREbzNez6470wD1wZk6EDvfK21KFoebUkWz0Qe_BLZMLXAQuY6GvRwPbYIj3HjclPKjmzc8hdHgbMjd6F6h54ViZSy5yDmNIZcdbkvXy01k8dW6xjlq3tHMLY"/>
</div>
<h1 class="font-headline-md text-headline-md-mobile font-semibold text-primary dark:text-primary-fixed-dim">AI Smart Recipe</h1>
</div>
<button class="p-2 text-on-surface-variant dark:text-surface-variant hover:bg-surface-variant/50 dark:hover:bg-surface-variant/20 transition-colors duration-200 rounded-full">
<span class="material-symbols-outlined">calendar_today</span>
</button>
</header>
<main class="pt-20 px-4 max-w-2xl mx-auto">
<!-- Weekly Calorie Trend Section -->
<section class="mb-lg">
<h2 class="font-title-lg text-title-lg mb-4 px-2">Weekly Performance</h2>
<div class="bg-surface-container-low rounded-lg p-6 border border-outline-variant/30">
<div class="flex justify-between items-end mb-6">
<div>
<p class="font-label-sm text-label-sm text-on-surface-variant uppercase tracking-wider">Avg Daily Intake</p>
<p class="font-headline-lg text-headline-lg text-primary">2,140 kcal</p>
</div>
<div class="text-right">
<p class="font-label-sm text-label-sm text-secondary font-semibold">+4% vs last week</p>
</div>
</div>
<div class="chart-container">
<svg class="w-full h-full" preserveaspectratio="none" viewbox="0 0 400 150">
<!-- Grid Lines -->
<line class="text-outline-variant/20" stroke="currentColor" stroke-dasharray="4" x1="0" x2="400" y1="120" y2="120"></line>
<line class="text-outline-variant/20" stroke="currentColor" stroke-dasharray="4" x1="0" x2="400" y1="80" y2="80"></line>
<line class="text-outline-variant/20" stroke="currentColor" stroke-dasharray="4" x1="0" x2="400" y1="40" y2="40"></line>
<!-- Area Fill -->
<path class="fill-primary/5" d="M0,100 L66,120 L132,70 L198,90 L264,40 L330,60 L400,30 L400,150 L0,150 Z"></path>
<!-- Line Chart -->
<path class="text-primary-container" d="M0,100 L66,120 L132,70 L198,90 L264,40 L330,60 L400,30" fill="none" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="3"></path>
<!-- Data Points -->
<circle class="fill-primary" cx="0" cy="100" r="4"></circle>
<circle class="fill-primary" cx="66" cy="120" r="4"></circle>
<circle class="fill-primary" cx="132" cy="70" r="4"></circle>
<circle class="fill-primary" cx="198" cy="90" r="4"></circle>
<circle class="fill-primary" cx="264" cy="40" r="4"></circle>
<circle class="fill-primary" cx="330" cy="60" r="4"></circle>
<circle class="fill-primary" cx="400" cy="30" r="4"></circle>
</svg>
<div class="flex justify-between mt-2 font-label-sm text-label-sm text-on-surface-variant">
<span>Mon</span>
<span>Tue</span>
<span>Wed</span>
<span>Thu</span>
<span>Fri</span>
<span>Sat</span>
<span>Sun</span>
</div>
</div>
</div>
</section>
<!-- History List -->
<section class="space-y-4">
<h2 class="font-title-lg text-title-lg mb-2 px-2">Recent Logs</h2>
<!-- Day Item: Today -->
<div class="day-card group border-b border-outline-variant/20 overflow-hidden transition-all duration-300">
<button class="w-full py-4 flex items-center justify-between px-2 hover:bg-surface-container-high/50 rounded-lg transition-colors" onclick="toggleExpand(this)">
<div class="flex items-center gap-4">
<div class="w-12 h-12 rounded-full bg-secondary-container flex flex-col items-center justify-center">
<span class="font-label-sm text-label-sm text-on-secondary-container">Oct</span>
<span class="font-title-md text-title-md font-bold text-on-secondary-container">24</span>
</div>
<div class="text-left">
<p class="font-title-md text-title-md font-semibold">Today, Thursday</p>
<p class="font-body-md text-body-md text-on-surface-variant">2,250 kcal total</p>
</div>
</div>
<span class="material-symbols-outlined chevron transition-transform text-on-surface-variant">expand_more</span>
</button>
<div class="expandable-content">
<div class="p-4 space-y-3">
<!-- Meal Item -->
<div class="flex items-center gap-4 bg-surface-container-highest/30 p-3 rounded-lg">
<img alt="Breakfast" class="w-16 h-16 rounded-md object-cover" data-alt="A delicious breakfast bowl featuring creamy yogurt topped with vibrant fresh berries, golden granola, and a drizzle of honey. The image is shot in soft, natural morning light on a rustic wooden table, creating a warm, inviting, and healthy atmosphere consistent with a serene culinary lifestyle." src="https://lh3.googleusercontent.com/aida-public/AB6AXuB-d63Rylpwja3G35z9iuFxOBf8z5CWXF9Dimp4fz47PsiiyyNOyaQmyqcA_J2kye60IlLflliMBMfMDV3fXAZgy1_Y3In40vPiSjP6mvQMca9GzzV737jkxJw3T0BjLD0vHPnzN4qjF_n67UdyNymLzuP0pOspok2JEIZdldR3XqzxjA5Iob_TAi1SF-V_vRTswFZ8zFs_SfquTO4cEhWhmJyiLPbCDweTmy1MZmgNHNU_D0PqAUejdT8OzxiREKl4Hfb3Kci1D2Gv"/>
<div class="flex-1">
<div class="flex justify-between">
<p class="font-label-lg text-label-lg font-bold text-primary">Breakfast</p>
<span class="font-label-sm text-label-sm text-on-surface-variant">08:30 AM</span>
</div>
<p class="font-body-md text-body-md">Berry Smoothie Bowl</p>
<p class="font-label-sm text-label-sm text-secondary">420 kcal</p>
</div>
</div>
<!-- Meal Item -->
<div class="flex items-center gap-4 bg-surface-container-highest/30 p-3 rounded-lg">
<img alt="Lunch" class="w-16 h-16 rounded-md object-cover" data-alt="A fresh, vibrant Mediterranean salad in a ceramic bowl, featuring colorful cherry tomatoes, cucumbers, Kalamata olives, and crumbled feta cheese. The lighting is bright and clear, emphasizing the textures of the fresh vegetables and the vitality green aesthetic of the healthy meal planning app." src="https://lh3.googleusercontent.com/aida-public/AB6AXuAAUr_3QmC066Mzsq4iX9qQDyJwCvY93bqSskPMa-mhjOKOELdIuAqZHsPn5L3X501vnV9jm_MEMYFxUvL27fg1MvaScY_KeF1NMtkGPAQmlHsCl7BIUVIhJtVHzDhUbHy2oh8tWCx3GvulCh1exf0zILyZVOoTQqu0GqvCmLyq-PfUg6PcjoEh_P22T-cK5EKEQXQftGKK_xJQO2l2K44EIp6b4LU8p1LpvPjFAiq7Wa5BUTX_BpL9pGA5D2pf25KfQrO_5UdxnNwl"/>
<div class="flex-1">
<div class="flex justify-between">
<p class="font-label-lg text-label-lg font-bold text-primary">Lunch</p>
<span class="font-label-sm text-label-sm text-on-surface-variant">01:15 PM</span>
</div>
<p class="font-body-md text-body-md">Quinoa Greek Salad</p>
<p class="font-label-sm text-label-sm text-secondary">680 kcal</p>
</div>
</div>
<!-- Meal Item -->
<div class="flex items-center gap-4 bg-surface-container-highest/30 p-3 rounded-lg">
<img alt="Dinner" class="w-16 h-16 rounded-md object-cover" data-alt="Gourmet seared salmon fillet served with tender asparagus spears and roasted lemon slices on a modern matte plate. The scene is lit with sophisticated, warm ambient lighting that highlights the flaky texture of the fish and the vibrant greens, creating a premium professional kitchen feel." src="https://lh3.googleusercontent.com/aida-public/AB6AXuAwBnMzcWMguE6UHFrl8cS03Iz85u1-hhQfkpxRWEWlqGgYCLksGatodOKkxPckitVhFpzYkrkS7AAp9GShvbNdOyNstyXHAEbPRUSM5fdDdFvIFO738qxukwS_bPcY1YNfx31m5bghLHL-sx4PFRPNIduY9iTgHayyCBRaUU-U08LY1OJsDuMwoCnHSivmfFMDmFe9bHZE3WzVkISHZ0IZHcPQ8dUb4OoyYMbKwTYXgKSnMwDQzZ60Ngg7G2MgZKHCgCyUwMA8nKNc"/>
<div class="flex-1">
<div class="flex justify-between">
<p class="font-label-lg text-label-lg font-bold text-primary">Dinner</p>
<span class="font-label-sm text-label-sm text-on-surface-variant">07:45 PM</span>
</div>
<p class="font-body-md text-body-md">Grilled Salmon &amp; Asparagus</p>
<p class="font-label-sm text-label-sm text-secondary">1,150 kcal</p>
</div>
</div>
</div>
</div>
</div>
<!-- Day Item: Yesterday -->
<div class="day-card group border-b border-outline-variant/20 overflow-hidden transition-all duration-300">
<button class="w-full py-4 flex items-center justify-between px-2 hover:bg-surface-container-high/50 rounded-lg transition-colors" onclick="toggleExpand(this)">
<div class="flex items-center gap-4">
<div class="w-12 h-12 rounded-full bg-surface-container-high flex flex-col items-center justify-center">
<span class="font-label-sm text-label-sm text-on-surface-variant">Oct</span>
<span class="font-title-md text-title-md font-bold text-on-surface">23</span>
</div>
<div class="text-left">
<p class="font-title-md text-title-md font-semibold">Yesterday, Wednesday</p>
<p class="font-body-md text-body-md text-on-surface-variant">2,010 kcal total</p>
</div>
</div>
<span class="material-symbols-outlined chevron transition-transform text-on-surface-variant">expand_more</span>
</button>
<div class="expandable-content">
<div class="p-4 space-y-3">
<p class="text-center font-body-md text-on-surface-variant py-4 italic">Loading historical meal data...</p>
</div>
</div>
</div>
<!-- Day Item: Oct 22 -->
<div class="day-card group border-b border-outline-variant/20 overflow-hidden transition-all duration-300">
<button class="w-full py-4 flex items-center justify-between px-2 hover:bg-surface-container-high/50 rounded-lg transition-colors" onclick="toggleExpand(this)">
<div class="flex items-center gap-4">
<div class="w-12 h-12 rounded-full bg-surface-container-high flex flex-col items-center justify-center">
<span class="font-label-sm text-label-sm text-on-surface-variant">Oct</span>
<span class="font-title-md text-title-md font-bold text-on-surface">22</span>
</div>
<div class="text-left">
<p class="font-title-md text-title-md font-semibold">Tuesday</p>
<p class="font-body-md text-body-md text-on-surface-variant">1,890 kcal total</p>
</div>
</div>
<span class="material-symbols-outlined chevron transition-transform text-on-surface-variant">expand_more</span>
</button>
<div class="expandable-content">
<div class="p-4 space-y-3">
<p class="text-center font-body-md text-on-surface-variant py-4 italic">Loading historical meal data...</p>
</div>
</div>
</div>
</section>
</main>
<!-- BottomNavBar -->
<nav class="fixed bottom-0 left-0 w-full flex justify-around items-center px-4 py-3 pb-safe bg-surface-container/80 backdrop-blur-md dark:bg-surface-container-highest/80 shadow-lg rounded-t-xl z-50">
<a class="flex flex-col items-center justify-center text-on-surface-variant dark:text-surface-variant p-2 hover:bg-surface-variant dark:hover:bg-inverse-surface transition-transform duration-150 scale-95 active:scale-90" href="#">
<span class="material-symbols-outlined">home</span>
<span class="font-label-lg text-label-lg">Home</span>
</a>
<a class="flex flex-col items-center justify-center bg-primary-container text-on-primary-container dark:bg-primary-fixed-dim dark:text-on-primary-fixed rounded-full px-5 py-1 transition-transform duration-150 scale-95 active:scale-90" href="#">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 1;">history</span>
<span class="font-label-lg text-label-lg">History</span>
</a>
<a class="flex flex-col items-center justify-center text-on-surface-variant dark:text-surface-variant p-2 hover:bg-surface-variant dark:hover:bg-inverse-surface transition-transform duration-150 scale-95 active:scale-90" href="#">
<span class="material-symbols-outlined">settings</span>
<span class="font-label-lg text-label-lg">Settings</span>
</a>
</nav>
<script>
        function toggleExpand(element) {
            const card = element.parentElement;
            const isOpen = card.classList.contains('expanded');
            
            // Close other open cards (optional, for accordion effect)
            /*
            document.querySelectorAll('.day-card').forEach(c => {
                if (c !== card) c.classList.remove('expanded');
            });
            */

            card.classList.toggle('expanded');
        }

        // Simple pulse effect for the active data point
        function animatePoints() {
            const circles = document.querySelectorAll('circle');
            circles.forEach((circle, i) => {
                setTimeout(() => {
                    circle.classList.add('transition-all', 'duration-500', 'scale-125');
                    setTimeout(() => circle.classList.remove('scale-125'), 500);
                }, i * 200);
            });
        }
        
        // Trigger animation on load
        window.addEventListener('DOMContentLoaded', animatePoints);
    </script>
</body></html>

<!-- 历史记录页 -->
<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>Settings - AI Smart Recipe</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<script id="tailwind-config">
      tailwind.config = {
        darkMode: "class",
        theme: {
          extend: {
            "colors": {
                    "surface-container": "#eeeeed",
                    "surface-container-low": "#f4f3f2",
                    "inverse-surface": "#2f3130",
                    "outline-variant": "#e0c0b2",
                    "surface-variant": "#e3e2e1",
                    "inverse-on-surface": "#f1f0f0",
                    "secondary": "#006e1c",
                    "error": "#ba1a1a",
                    "tertiary-fixed": "#ffddb4",
                    "error-container": "#ffdad6",
                    "on-primary": "#ffffff",
                    "primary": "#a14000",
                    "inverse-primary": "#ffb694",
                    "surface-container-high": "#e9e8e7",
                    "on-secondary-fixed-variant": "#005313",
                    "on-primary-fixed": "#351000",
                    "tertiary-fixed-dim": "#ffb954",
                    "primary-fixed-dim": "#ffb694",
                    "surface-container-lowest": "#ffffff",
                    "on-secondary-container": "#00731e",
                    "secondary-fixed": "#94f990",
                    "surface-dim": "#dadad9",
                    "primary-container": "#f26d21",
                    "surface-container-highest": "#e3e2e1",
                    "primary-fixed": "#ffdbcc",
                    "on-secondary": "#ffffff",
                    "on-primary-container": "#521d00",
                    "surface": "#faf9f8",
                    "on-surface-variant": "#584238",
                    "on-tertiary": "#ffffff",
                    "on-error": "#ffffff",
                    "secondary-fixed-dim": "#78dc77",
                    "on-tertiary-fixed": "#291800",
                    "secondary-container": "#91f78e",
                    "surface-tint": "#a14000",
                    "tertiary-container": "#c8881f",
                    "on-primary-fixed-variant": "#7b2f00",
                    "background": "#faf9f8",
                    "outline": "#8c7166",
                    "on-error-container": "#93000a",
                    "on-tertiary-fixed-variant": "#633f00",
                    "on-secondary-fixed": "#002204",
                    "on-tertiary-container": "#422800",
                    "surface-bright": "#faf9f8",
                    "on-surface": "#1a1c1c",
                    "tertiary": "#835500",
                    "on-background": "#1a1c1c"
            },
            "borderRadius": {
                    "DEFAULT": "1rem",
                    "lg": "2rem",
                    "xl": "3rem",
                    "full": "9999px"
            },
            "spacing": {
                    "xl": "32px",
                    "lg": "24px",
                    "margin-desktop": "32px",
                    "baseline": "4px",
                    "gutter": "16px",
                    "md": "16px",
                    "xs": "4px",
                    "margin-tablet": "24px",
                    "margin-mobile": "16px",
                    "sm": "8px"
            },
            "fontFamily": {
                    "headline-lg": ["Inter"],
                    "display-lg": ["Inter"],
                    "label-sm": ["Inter"],
                    "body-md": ["Inter"],
                    "title-md": ["Inter"],
                    "headline-md": ["Inter"],
                    "label-lg": ["Inter"],
                    "headline-lg-mobile": ["Inter"],
                    "title-lg": ["Inter"],
                    "body-lg": ["Inter"]
            },
            "fontSize": {
                    "headline-lg": ["32px", {"lineHeight": "40px", "fontWeight": "600"}],
                    "display-lg": ["57px", {"lineHeight": "64px", "letterSpacing": "-0.25px", "fontWeight": "700"}],
                    "label-sm": ["11px", {"lineHeight": "16px", "letterSpacing": "0.5px", "fontWeight": "500"}],
                    "body-md": ["14px", {"lineHeight": "20px", "letterSpacing": "0.25px", "fontWeight": "400"}],
                    "title-md": ["16px", {"lineHeight": "24px", "letterSpacing": "0.15px", "fontWeight": "500"}],
                    "headline-md": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                    "label-lg": ["14px", {"lineHeight": "20px", "letterSpacing": "0.1px", "fontWeight": "500"}],
                    "headline-lg-mobile": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                    "title-lg": ["22px", {"lineHeight": "28px", "fontWeight": "500"}],
                    "body-lg": ["16px", {"lineHeight": "24px", "letterSpacing": "0.5px", "fontWeight": "400"}]
            }
          },
        },
      }
    </script>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        body { font-family: 'Inter', sans-serif; }
        .no-scrollbar::-webkit-scrollbar { display: none; }
        .no-scrollbar { -ms-overflow-style: none; scrollbar-width: none; }
    </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
  </head>
<body class="bg-surface text-on-surface min-h-screen">
<!-- TopAppBar -->
<header class="bg-surface dark:bg-on-surface flex justify-between items-center w-full px-margin-mobile h-16 fixed top-0 z-50">
<div class="flex items-center gap-4">
<div class="w-10 h-10 rounded-full overflow-hidden bg-surface-container">
<img alt="User Profile" class="w-full h-full object-cover" data-alt="A professional, high-quality studio portrait of a friendly individual with soft, warm lighting. The style is clean and modern, following a light-mode aesthetic with a blurred, minimalist background. The color palette is composed of natural skin tones and soft whites, embodying a sense of culinary serenity and wellness." src="https://lh3.googleusercontent.com/aida-public/AB6AXuBdEcq29IjEt-OmvZc3H26fRIimH73KxC0jwoPf9fuG9hIdAXC590h47qQIkmV19NvMlQMf8bcUsADBQRlb7f0rSMWX2hjXdu_b_RsWIR0stdG3q_j-7rzueoUSuTbZr62VWz0BGWYQ3YWnhG9RrDEsQqPbE7e_rYwDYxRmUhI7eVehXSdfRVun9Bn-mpT4c1JA8fRXF3c4Og02jDqmY0E6sDJkuJst2Gs8Co48TZ0NQ4R48vGN7nXXX1OMneUFrba2T-KGu7NmaHxA"/>
</div>
<h1 class="font-headline-md text-headline-md-mobile font-semibold text-primary dark:text-primary-fixed-dim">AI Smart Recipe</h1>
</div>
<button class="text-primary dark:text-primary-fixed-dim hover:bg-surface-variant/50 dark:hover:bg-surface-variant/20 p-2 rounded-full transition-colors duration-200">
<span class="material-symbols-outlined" data-icon="calendar_today">calendar_today</span>
</button>
</header>
<main class="pt-20 pb-32 px-margin-mobile max-w-2xl mx-auto space-y-xl">
<!-- Profile Section -->
<section class="space-y-md">
<h2 class="font-title-lg text-title-lg text-on-surface px-sm">Profile</h2>
<div class="bg-surface-container-low rounded-lg p-lg space-y-lg shadow-sm border border-surface-variant/30">
<div class="flex items-center gap-lg">
<div class="relative group">
<img alt="Edit Avatar" class="w-20 h-20 rounded-full object-cover border-2 border-primary-fixed" data-alt="A detailed close-up of a user avatar placeholder in a professional setting. Soft overhead lighting mimics a clean kitchen environment. The overall aesthetic is minimalist and modern, featuring warm tones and high-key brightness consistent with a wellness-focused application." src="https://lh3.googleusercontent.com/aida-public/AB6AXuCBYcHZafhHJDcHkje4jv4wVDsy4o-HGdF8Ld_uX3EmnC5wVWQ84Y0e5W3G5pMwIza5sCHpCPfIoYiMOGE64zB0S83LfLso3apus8EdQX2hYl2UZHDbu774oR_9UdDVqn0U-LcfT3aaauNOL5A08IsUgu8mV_Hi_iV4wlBXh-op4PkFLuaxvtkzGe91LT-LqBtNk-rnTG7ftN-knRdLY9pOUxzikfcAQPR6oF5X0eyMg3FrUpTcepuxkEwcNyDSfxW_shzhvGopnFMv"/>
<button class="absolute bottom-0 right-0 bg-primary text-on-primary p-1.5 rounded-full shadow-lg">
<span class="material-symbols-outlined text-[18px]" data-icon="edit">edit</span>
</button>
</div>
<div class="flex-1 space-y-xs">
<label class="font-label-sm text-label-sm text-outline px-1">Display Name</label>
<input class="w-full bg-surface-container-lowest border-none rounded-md px-md py-sm font-body-lg text-body-lg focus:ring-2 focus:ring-primary-container" type="text" value="Alex Thompson"/>
</div>
</div>
<div class="space-y-xs">
<label class="font-label-sm text-label-sm text-outline px-1">Culinary Goals</label>
<textarea class="w-full bg-surface-container-lowest border-none rounded-md px-md py-sm font-body-lg text-body-lg focus:ring-2 focus:ring-primary-container resize-none" rows="2">Health-conscious, low-carb meal planning for a busy work week.</textarea>
</div>
</div>
</section>
<!-- AI Configuration Section -->
<section class="space-y-md">
<div class="flex items-center gap-sm px-sm">
<span class="material-symbols-outlined text-primary" data-icon="smart_toy">smart_toy</span>
<h2 class="font-title-lg text-title-lg text-on-surface">AI Configuration</h2>
</div>
<div class="bg-surface-container-low rounded-lg p-lg space-y-lg shadow-sm border border-surface-variant/30">
<div class="space-y-xs">
<label class="font-label-sm text-label-sm text-outline px-1">API Base URL</label>
<input class="w-full bg-surface-container-lowest border-none rounded-md px-md py-sm font-body-lg text-body-lg focus:ring-2 focus:ring-primary-container" placeholder="https://api.openai.com/v1" type="url"/>
</div>
<div class="space-y-xs">
<label class="font-label-sm text-label-sm text-outline px-1">API Key</label>
<div class="relative">
<input class="w-full bg-surface-container-lowest border-none rounded-md px-md py-sm font-body-lg text-body-lg focus:ring-2 focus:ring-primary-container" type="password" value="sk-••••••••••••••••••••"/>
<button class="absolute right-3 top-1/2 -translate-y-1/2 text-outline">
<span class="material-symbols-outlined" data-icon="visibility">visibility</span>
</button>
</div>
</div>
<div class="space-y-xs">
<label class="font-label-sm text-label-sm text-outline px-1">Model Name</label>
<select class="w-full bg-surface-container-lowest border-none rounded-md px-md py-sm font-body-lg text-body-lg focus:ring-2 focus:ring-primary-container appearance-none">
<option>gpt-4-turbo-preview</option>
<option>gpt-3.5-turbo</option>
<option>claude-3-opus</option>
</select>
</div>
</div>
</section>
<!-- App Settings Section -->
<section class="space-y-md">
<h2 class="font-title-lg text-title-lg text-on-surface px-sm">App Settings</h2>
<div class="bg-surface-container-low rounded-lg shadow-sm border border-surface-variant/30 overflow-hidden">
<!-- Theme Toggle -->
<div class="flex items-center justify-between p-lg hover:bg-surface-variant/20 transition-colors">
<div class="flex items-center gap-md">
<span class="material-symbols-outlined text-outline" data-icon="dark_mode">dark_mode</span>
<div>
<p class="font-body-lg text-body-lg">Theme</p>
<p class="font-label-sm text-label-sm text-outline">Switch between light and dark mode</p>
</div>
</div>
<button class="w-12 h-6 bg-surface-container-highest rounded-full relative transition-colors duration-300" id="theme-toggle">
<div class="absolute left-1 top-1 w-4 h-4 bg-primary rounded-full transform transition-transform duration-300"></div>
</button>
</div>
<!-- Divider -->
<div class="h-px bg-surface-variant/30 mx-lg"></div>
<!-- Notifications -->
<div class="flex items-center justify-between p-lg hover:bg-surface-variant/20 transition-colors">
<div class="flex items-center gap-md">
<span class="material-symbols-outlined text-outline" data-icon="notifications">notifications</span>
<div>
<p class="font-body-lg text-body-lg">Notifications</p>
<p class="font-label-sm text-label-sm text-outline">Meal reminders and AI tips</p>
</div>
</div>
<button class="w-12 h-6 bg-primary-container rounded-full relative transition-colors duration-300">
<div class="absolute right-1 top-1 w-4 h-4 bg-on-primary rounded-full transform transition-transform duration-300"></div>
</button>
</div>
</div>
</section>
<!-- About Section -->
<section class="space-y-md">
<h2 class="font-title-lg text-title-lg text-on-surface px-sm">About</h2>
<div class="bg-surface-container-low rounded-lg p-lg shadow-sm border border-surface-variant/30 space-y-md">
<div class="flex justify-between items-center">
<p class="font-body-lg text-body-lg">Version</p>
<p class="font-body-md text-body-md text-outline">2.4.0-stable</p>
</div>
<button class="w-full flex justify-between items-center group">
<p class="font-body-lg text-body-lg">Terms of Service</p>
<span class="material-symbols-outlined text-outline group-hover:text-primary transition-colors" data-icon="chevron_right">chevron_right</span>
</button>
<button class="w-full flex justify-between items-center group">
<p class="font-body-lg text-body-lg">Privacy Policy</p>
<span class="material-symbols-outlined text-outline group-hover:text-primary transition-colors" data-icon="chevron_right">chevron_right</span>
</button>
</div>
</section>
</main>
<!-- BottomNavBar -->
<nav class="fixed bottom-0 left-0 w-full flex justify-around items-center px-4 py-3 pb-safe bg-surface-container/80 backdrop-blur-md dark:bg-surface-container-highest/80 shadow-lg z-50 rounded-t-xl">
<button class="flex flex-col items-center justify-center text-on-surface-variant dark:text-surface-variant p-2 hover:bg-surface-variant dark:hover:bg-inverse-surface scale-95 active:scale-90 transition-transform duration-150">
<span class="material-symbols-outlined" data-icon="home">home</span>
<span class="font-label-lg text-label-lg">Home</span>
</button>
<button class="flex flex-col items-center justify-center text-on-surface-variant dark:text-surface-variant p-2 hover:bg-surface-variant dark:hover:bg-inverse-surface scale-95 active:scale-90 transition-transform duration-150">
<span class="material-symbols-outlined" data-icon="history">history</span>
<span class="font-label-lg text-label-lg">History</span>
</button>
<button class="flex flex-col items-center justify-center bg-primary-container text-on-primary-container dark:bg-primary-fixed-dim dark:text-on-primary-fixed rounded-full px-5 py-1 scale-95 active:scale-90 transition-transform duration-150">
<span class="material-symbols-outlined" data-icon="settings" style="font-variation-settings: 'FILL' 1;">settings</span>
<span class="font-label-lg text-label-lg">Settings</span>
</button>
</nav>
<script>
        // Light/Dark mode toggle logic
        const themeToggle = document.getElementById('theme-toggle');
        const html = document.documentElement;
        let isDarkMode = false;

        themeToggle.addEventListener('click', () => {
            isDarkMode = !isDarkMode;
            if (isDarkMode) {
                html.classList.add('dark');
                themeToggle.classList.remove('bg-surface-container-highest');
                themeToggle.classList.add('bg-primary-container');
                themeToggle.querySelector('div').classList.add('translate-x-6');
            } else {
                html.classList.remove('dark');
                themeToggle.classList.add('bg-surface-container-highest');
                themeToggle.classList.remove('bg-primary-container');
                themeToggle.querySelector('div').classList.remove('translate-x-6');
            }
        });

        // Simple scale interaction for inputs
        document.querySelectorAll('input, textarea, select').forEach(el => {
            el.addEventListener('focus', () => {
                el.parentElement.classList.add('scale-[1.01]');
                el.parentElement.style.transition = 'transform 0.2s ease';
            });
            el.addEventListener('blur', () => {
                el.parentElement.classList.remove('scale-[1.01]');
            });
        });
    </script>
</body></html>

<!-- 设置页 - 账户与配置 -->
<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<script id="tailwind-config">
      tailwind.config = {
        darkMode: "class",
        theme: {
          extend: {
            "colors": {
                    "tertiary-container": "#c8881f",
                    "surface-bright": "#faf9f8",
                    "on-secondary-fixed-variant": "#005313",
                    "on-surface-variant": "#584238",
                    "on-primary-fixed-variant": "#7b2f00",
                    "secondary-container": "#91f78e",
                    "surface": "#faf9f8",
                    "on-primary": "#ffffff",
                    "inverse-primary": "#ffb694",
                    "on-tertiary-fixed-variant": "#633f00",
                    "on-primary-fixed": "#351000",
                    "on-tertiary-container": "#422800",
                    "on-secondary-fixed": "#002204",
                    "primary-fixed": "#ffdbcc",
                    "surface-container-lowest": "#ffffff",
                    "tertiary-fixed": "#ffddb4",
                    "surface-dim": "#dadad9",
                    "surface-container-low": "#f4f3f2",
                    "outline-variant": "#e0c0b2",
                    "on-tertiary-fixed": "#291800",
                    "surface-container-highest": "#e3e2e1",
                    "secondary-fixed": "#94f990",
                    "primary-fixed-dim": "#ffb694",
                    "error": "#ba1a1a",
                    "inverse-on-surface": "#f1f0f0",
                    "surface-tint": "#a14000",
                    "error-container": "#ffdad6",
                    "tertiary": "#835500",
                    "on-error-container": "#93000a",
                    "surface-container-high": "#e9e8e7",
                    "primary": "#a14000",
                    "on-surface": "#1a1c1c",
                    "inverse-surface": "#2f3130",
                    "on-tertiary": "#ffffff",
                    "on-background": "#1a1c1c",
                    "surface-container": "#eeeeed",
                    "tertiary-fixed-dim": "#ffb954",
                    "on-error": "#ffffff",
                    "on-secondary-container": "#00731e",
                    "outline": "#8c7166",
                    "surface-variant": "#e3e2e1",
                    "on-primary-container": "#521d00",
                    "secondary-fixed-dim": "#78dc77",
                    "background": "#faf9f8",
                    "on-secondary": "#ffffff",
                    "primary-container": "#f26d21",
                    "secondary": "#006e1c"
            },
            "borderRadius": {
                    "DEFAULT": "1rem",
                    "lg": "2rem",
                    "xl": "3rem",
                    "full": "9999px"
            },
            "spacing": {
                    "xs": "4px",
                    "md": "16px",
                    "xl": "32px",
                    "margin-mobile": "16px",
                    "margin-tablet": "24px",
                    "lg": "24px",
                    "margin-desktop": "32px",
                    "gutter": "16px",
                    "sm": "8px",
                    "baseline": "4px"
            },
            "fontFamily": {
                    "label-sm": ["Inter"],
                    "title-md": ["Inter"],
                    "headline-lg-mobile": ["Inter"],
                    "label-lg": ["Inter"],
                    "body-md": ["Inter"],
                    "headline-lg": ["Inter"],
                    "display-lg": ["Inter"],
                    "title-lg": ["Inter"],
                    "body-lg": ["Inter"],
                    "headline-md": ["Inter"]
            },
            "fontSize": {
                    "label-sm": ["11px", {"lineHeight": "16px", "letterSpacing": "0.5px", "fontWeight": "500"}],
                    "title-md": ["16px", {"lineHeight": "24px", "letterSpacing": "0.15px", "fontWeight": "500"}],
                    "headline-lg-mobile": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                    "label-lg": ["14px", {"lineHeight": "20px", "letterSpacing": "0.1px", "fontWeight": "500"}],
                    "body-md": ["14px", {"lineHeight": "20px", "letterSpacing": "0.25px", "fontWeight": "400"}],
                    "headline-lg": ["32px", {"lineHeight": "40px", "fontWeight": "600"}],
                    "display-lg": ["57px", {"lineHeight": "64px", "letterSpacing": "-0.25px", "fontWeight": "700"}],
                    "title-lg": ["22px", {"lineHeight": "28px", "fontWeight": "500"}],
                    "body-lg": ["16px", {"lineHeight": "24px", "letterSpacing": "0.5px", "fontWeight": "400"}],
                    "headline-md": ["28px", {"lineHeight": "36px", "fontWeight": "600"}]
            }
          },
        },
      }
    </script>
<style>
        body {
            background-color: #faf9f8;
            color: #1a1c1c;
            font-family: 'Inter', sans-serif;
            -webkit-font-smoothing: antialiased;
        }
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        .selection-card {
            transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
        }
        .selection-card.active {
            border-color: #a14000;
            background-color: #ffdbcc;
        }
    </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
  </head>
<body class="min-h-screen flex flex-col">
<!-- Top Navigation Bar (Suppressed on focused Onboarding, but using Logo for Identity) -->
<header class="flex justify-between items-center w-full px-margin-mobile h-16 bg-surface">
<div class="font-headline-md text-headline-md-mobile font-semibold text-primary">AI Smart Recipe</div>
<button class="w-10 h-10 flex items-center justify-center rounded-full hover:bg-surface-variant/50 transition-colors">
<span class="material-symbols-outlined text-on-surface-variant">close</span>
</button>
</header>
<main class="flex-1 px-margin-mobile pt-sm pb-xl max-w-2xl mx-auto w-full">
<!-- Progress Bar -->
<div class="w-full bg-surface-container-highest h-2 rounded-full mb-xl overflow-hidden">
<div class="bg-primary h-full transition-all duration-700 ease-out rounded-full" style="width: 40%"></div>
</div>
<!-- Header Content -->
<div class="mb-xl">
<h1 class="font-headline-lg text-headline-lg-mobile text-on-surface mb-sm">How active are you?</h1>
<p class="font-body-lg text-body-lg text-on-surface-variant">This helps us calculate your daily calorie needs.</p>
</div>
<!-- Options Grid -->
<div class="grid grid-cols-1 gap-md">
<!-- Option 1: Sedentary -->
<button class="selection-card group flex items-center p-md bg-surface-container-low border-2 border-transparent rounded-lg text-left hover:border-outline-variant focus:outline-none" onclick="selectActivity(this)">
<div class="w-12 h-12 flex items-center justify-center bg-surface-container-highest rounded-full text-primary group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 0;">laptop_mac</span>
</div>
<div class="ml-md">
<div class="font-title-md text-title-md text-on-surface">Sedentary</div>
<div class="font-body-md text-body-md text-on-surface-variant">Office job, little exercise</div>
</div>
</button>
<!-- Option 2: Lightly Active -->
<button class="selection-card group flex items-center p-md bg-surface-container-low border-2 border-transparent rounded-lg text-left hover:border-outline-variant focus:outline-none" onclick="selectActivity(this)">
<div class="w-12 h-12 flex items-center justify-center bg-surface-container-highest rounded-full text-primary group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 0;">directions_walk</span>
</div>
<div class="ml-md">
<div class="font-title-md text-title-md text-on-surface">Lightly Active</div>
<div class="font-body-md text-body-md text-on-surface-variant">Light exercise 1-3 days/week</div>
</div>
</button>
<!-- Option 3: Moderately Active -->
<button class="selection-card group flex items-center p-md bg-surface-container-low border-2 border-transparent rounded-lg text-left hover:border-outline-variant focus:outline-none" onclick="selectActivity(this)">
<div class="w-12 h-12 flex items-center justify-center bg-surface-container-highest rounded-full text-primary group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 0;">fitness_center</span>
</div>
<div class="ml-md">
<div class="font-title-md text-title-md text-on-surface">Moderately Active</div>
<div class="font-body-md text-body-md text-on-surface-variant">Moderate exercise 3-5 days/week</div>
</div>
</button>
<!-- Option 4: Very Active -->
<button class="selection-card group flex items-center p-md bg-surface-container-low border-2 border-transparent rounded-lg text-left hover:border-outline-variant focus:outline-none active" onclick="selectActivity(this)">
<div class="w-12 h-12 flex items-center justify-center bg-surface-container-highest rounded-full text-primary group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 0;">bolt</span>
</div>
<div class="ml-md">
<div class="font-title-md text-title-md text-on-surface">Very Active</div>
<div class="font-body-md text-body-md text-on-surface-variant">Hard exercise 6-7 days/week</div>
</div>
</button>
</div>
<!-- Illustration / Mood Decor -->
<div class="mt-xl relative rounded-lg overflow-hidden h-48 sm:h-64 shadow-lg group">
<img class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-700" data-alt="A bright and airy kitchen setting with high-key lighting, featuring fresh healthy ingredients like avocados and greens on a marble countertop. In the background, a person in athletic wear is preparing a healthy post-workout meal. The aesthetic is clean, minimalist, and serene, utilizing a warm primary orange and soft vitality green palette to evoke professional health and culinary serenity." src="https://lh3.googleusercontent.com/aida-public/AB6AXuDROuvTj8-MTEgfoldMDbYC0dqL3EQMj2Z0zI8aDP4kmNXnnoIcP2BLjSPrDmmWigq7Zop08WztUhEUtH6Wu68NCLRDdK7pxb-kwuxPCkLNj8JjJ0VPzX3GIykytdJlnv4qGbFJixrdXQCcizVzLrE9z88zpbSIFGD-u_L7QXjSar82pq9Y6Bob76rc86vnbgexv2Hes2GROwAOcX7er6s-AxQfq-2hsYI_DUhvyv-I4mG9HHx15S7xHVyyBEt59dEcXQNd27dqQrqt"/>
<div class="absolute inset-0 bg-gradient-to-t from-black/40 to-transparent"></div>
<div class="absolute bottom-md left-md text-white">
<span class="font-label-lg text-label-lg px-sm py-xs bg-secondary rounded-full">Pro Tip</span>
<p class="font-body-md text-body-md mt-xs max-w-xs">Most people overestimate their activity. Be honest for better results!</p>
</div>
</div>
</main>
<!-- Bottom Actions -->
<footer class="sticky bottom-0 w-full bg-surface-container/80 backdrop-blur-md px-margin-mobile py-lg flex justify-between items-center">
<button class="font-label-lg text-label-lg text-on-surface-variant px-lg py-md hover:bg-surface-variant rounded-full transition-colors">
            Skip
        </button>
<button class="flex items-center gap-sm bg-primary text-on-primary font-label-lg text-label-lg px-xl py-md rounded-full shadow-lg hover:brightness-110 active:scale-95 transition-all">
            Next
            <span class="material-symbols-outlined">arrow_forward</span>
</button>
</footer>
<script>
        function selectActivity(element) {
            // Remove active class from all
            document.querySelectorAll('.selection-card').forEach(card => {
                card.classList.remove('active');
                card.querySelector('.material-symbols-outlined').style.fontVariationSettings = "'FILL' 0";
            });
            
            // Add to selected
            element.classList.add('active');
            element.querySelector('.material-symbols-outlined').style.fontVariationSettings = "'FILL' 1";
            
            // Subtle feedback
            element.classList.add('scale-95');
            setTimeout(() => element.classList.remove('scale-95'), 100);
        }

        // Initialize with Very Active as shown in prompt state
        window.onload = () => {
            const activeCard = document.querySelector('.selection-card.active');
            if(activeCard) {
                activeCard.querySelector('.material-symbols-outlined').style.fontVariationSettings = "'FILL' 1";
            }
        }
    </script>
</body></html>

<!-- 引导页 - 活动量 -->
<!DOCTYPE html>

<html lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>AI Smart Recipe - Onboarding</title>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@100..900&amp;display=swap" rel="stylesheet"/>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<script id="tailwind-config">
      tailwind.config = {
        darkMode: "class",
        theme: {
          extend: {
            "colors": {
                    "tertiary-container": "#c8881f",
                    "surface-bright": "#faf9f8",
                    "on-secondary-fixed-variant": "#005313",
                    "on-surface-variant": "#584238",
                    "on-primary-fixed-variant": "#7b2f00",
                    "secondary-container": "#91f78e",
                    "surface": "#faf9f8",
                    "on-primary": "#ffffff",
                    "inverse-primary": "#ffb694",
                    "on-tertiary-fixed-variant": "#633f00",
                    "on-primary-fixed": "#351000",
                    "on-tertiary-container": "#422800",
                    "on-secondary-fixed": "#002204",
                    "primary-fixed": "#ffdbcc",
                    "surface-container-lowest": "#ffffff",
                    "tertiary-fixed": "#ffddb4",
                    "surface-dim": "#dadad9",
                    "surface-container-low": "#f4f3f2",
                    "outline-variant": "#e0c0b2",
                    "on-tertiary-fixed": "#291800",
                    "surface-container-highest": "#e3e2e1",
                    "secondary-fixed": "#94f990",
                    "primary-fixed-dim": "#ffb694",
                    "error": "#ba1a1a",
                    "inverse-on-surface": "#f1f0f0",
                    "surface-tint": "#a14000",
                    "error-container": "#ffdad6",
                    "tertiary": "#835500",
                    "on-error-container": "#93000a",
                    "surface-container-high": "#e9e8e7",
                    "primary": "#a14000",
                    "on-surface": "#1a1c1c",
                    "inverse-surface": "#2f3130",
                    "on-tertiary": "#ffffff",
                    "on-background": "#1a1c1c",
                    "surface-container": "#eeeeed",
                    "tertiary-fixed-dim": "#ffb954",
                    "on-error": "#ffffff",
                    "on-secondary-container": "#00731e",
                    "outline": "#8c7166",
                    "surface-variant": "#e3e2e1",
                    "on-primary-container": "#521d00",
                    "secondary-fixed-dim": "#78dc77",
                    "background": "#faf9f8",
                    "on-secondary": "#ffffff",
                    "primary-container": "#f26d21",
                    "secondary": "#006e1c"
            },
            "borderRadius": {
                    "DEFAULT": "1rem",
                    "lg": "2rem",
                    "xl": "3rem",
                    "full": "9999px"
            },
            "spacing": {
                    "xs": "4px",
                    "md": "16px",
                    "xl": "32px",
                    "margin-mobile": "16px",
                    "margin-tablet": "24px",
                    "lg": "24px",
                    "margin-desktop": "32px",
                    "gutter": "16px",
                    "sm": "8px",
                    "baseline": "4px"
            },
            "fontFamily": {
                    "label-sm": ["Inter"],
                    "title-md": ["Inter"],
                    "headline-lg-mobile": ["Inter"],
                    "label-lg": ["Inter"],
                    "body-md": ["Inter"],
                    "headline-lg": ["Inter"],
                    "display-lg": ["Inter"],
                    "title-lg": ["Inter"],
                    "body-lg": ["Inter"],
                    "headline-md": ["Inter"]
            },
            "fontSize": {
                    "label-sm": ["11px", {"lineHeight": "16px", "letterSpacing": "0.5px", "fontWeight": "500"}],
                    "title-md": ["16px", {"lineHeight": "24px", "letterSpacing": "0.15px", "fontWeight": "500"}],
                    "headline-lg-mobile": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                    "label-lg": ["14px", {"lineHeight": "20px", "letterSpacing": "0.1px", "fontWeight": "500"}],
                    "body-md": ["14px", {"lineHeight": "20px", "letterSpacing": "0.25px", "fontWeight": "400"}],
                    "headline-lg": ["32px", {"lineHeight": "40px", "fontWeight": "600"}],
                    "display-lg": ["57px", {"lineHeight": "64px", "letterSpacing": "-0.25px", "fontWeight": "700"}],
                    "title-lg": ["22px", {"lineHeight": "28px", "fontWeight": "500"}],
                    "body-lg": ["16px", {"lineHeight": "24px", "letterSpacing": "0.5px", "fontWeight": "400"}],
                    "headline-md": ["28px", {"lineHeight": "36px", "fontWeight": "600"}]
            }
          },
        },
      }
    </script>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        .chip-active {
            @apply bg-secondary-container text-on-secondary-container border-secondary;
        }
        .custom-scrollbar::-webkit-scrollbar {
            width: 4px;
        }
        .custom-scrollbar::-webkit-scrollbar-thumb {
            background: #e0c0b2;
            border-radius: 10px;
        }
    </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
  </head>
<body class="bg-surface text-on-surface font-body-md text-body-md min-h-screen flex flex-col overflow-hidden">
<!-- Header Section (TopAppBar Guidance) -->
<header class="flex justify-between items-center w-full px-margin-mobile h-16 bg-surface z-10">
<div class="flex items-center gap-3">
<button class="p-2 hover:bg-surface-variant/50 rounded-full transition-colors">
<span class="material-symbols-outlined text-primary">chevron_left</span>
</button>
<h1 class="font-headline-md text-headline-md-mobile font-semibold text-primary">AI Smart Recipe</h1>
</div>
<div class="w-10 h-10 rounded-full overflow-hidden border-2 border-primary-fixed">
<img alt="User Profile" class="w-full h-full object-cover" data-alt="A professional and clean studio headshot of a friendly individual with soft, warm lighting. The background is a blurred, minimalist interior with neutral off-white tones, matching the culinary serenity aesthetic. The person has a gentle smile, conveying a sense of health and well-being. The overall image has a high-key, modern corporate feel with a focus on approachability." src="https://lh3.googleusercontent.com/aida-public/AB6AXuB5SZQE97ctDFm4sOo_XOYa2QnESdSxpNyTwOUsqCp2Oe-jt9hU_vf-n8ZmL9lE0s1uAE4LPxlN8rDs5y-5ZJuEQahxloOu4C1xf3wrcgK7GkbluSE0-ei3d5XfrsIof0nfeJy95VIHEXR8tRKcCZiZlGzJ3RZSFMTdOvvwncVNRD14bAlj2c_vb78ia_USthzzQZlrxGqqmZ3kPcFVd84jxrVdHh7WkaWBfSDbsqhMUc_DCO7Wjojvc4VHkTNJ7dAWhP0hUYpFLLhn"/>
</div>
</header>
<!-- Main Content Canvas -->
<main class="flex-1 flex flex-col px-margin-mobile pb-32 max-w-2xl mx-auto w-full overflow-y-auto custom-scrollbar">
<!-- Hero Image Card -->
<div class="mt-4 mb-xl relative group">
<div class="w-full h-48 rounded-lg overflow-hidden relative shadow-md transition-transform duration-300 group-hover:scale-[1.01]">
<img alt="Healthy Meal Options" class="w-full h-full object-cover" data-alt="A beautifully arranged overhead shot of various fresh, organic ingredients spread across a clean, light-colored wooden table. Vibrant greens, colorful vegetables, and gluten-free grains are neatly displayed in ceramic bowls. The lighting is bright and diffused, reminiscent of a serene morning kitchen atmosphere. The visual style is minimalist and professional, emphasizing fresh produce and vitality in line with the culinary serenity brand." src="https://lh3.googleusercontent.com/aida-public/AB6AXuAE5yMhI2k3g11tkydzauFVMLX1PWoQHUgLSUhR7kFz41RtLIQJenefbKf_xWXGsWyNm8LO10TImEZUtg0IHPDSB-R7sU811rCOZTrS_LgE_QnJapoxNRuQvL0vwO62-vNWXiQkJbb0RlP8E1J3Y9KC8xG4yTX9fTZjZ5Rnc1DpdiPLby6l5tqEiqlWX0u2mplxQr0yBh9w5G9ZXQ_oKq7o-HmVjhNnkk1OiedCyeNsW020T8OcA8zpFg0Jvg3sZxTQfh2H3SwM0znH"/>
<div class="absolute inset-0 bg-gradient-to-t from-on-surface/40 to-transparent"></div>
<div class="absolute bottom-4 left-4 text-white">
<span class="bg-secondary-container/90 text-on-secondary-container text-label-sm font-label-sm px-3 py-1 rounded-full backdrop-blur-sm">Health First</span>
</div>
</div>
</div>
<!-- Title and Description -->
<div class="space-y-sm mb-lg">
<h2 class="font-headline-lg-mobile text-headline-lg-mobile text-on-surface">Any health concerns?</h2>
<p class="font-body-lg text-body-lg text-on-surface-variant">Select any conditions or dietary restrictions to help us tailor your AI-generated meal plans.</p>
</div>
<!-- Selection Chips Bento-like Grid -->
<div class="grid grid-cols-1 sm:grid-cols-2 gap-sm" id="chip-container">
<!-- Diabetes -->
<button class="flex items-center gap-md p-md bg-surface-container-low border border-transparent rounded-lg hover:bg-surface-container hover:border-outline-variant transition-all text-left group" onclick="toggleChip(this)">
<div class="w-10 h-10 rounded-full bg-primary-fixed flex items-center justify-center text-primary group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined">glucose</span>
</div>
<span class="font-title-md text-title-md flex-1">Diabetes</span>
<span class="material-symbols-outlined opacity-0 group-[.chip-active]:opacity-100 transition-opacity text-secondary">check_circle</span>
</button>
<!-- Hypertension -->
<button class="flex items-center gap-md p-md bg-surface-container-low border border-transparent rounded-lg hover:bg-surface-container hover:border-outline-variant transition-all text-left group" onclick="toggleChip(this)">
<div class="w-10 h-10 rounded-full bg-primary-fixed flex items-center justify-center text-primary group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined">pulse_alert</span>
</div>
<span class="font-title-md text-title-md flex-1">Hypertension</span>
<span class="material-symbols-outlined opacity-0 group-[.chip-active]:opacity-100 transition-opacity text-secondary">check_circle</span>
</button>
<!-- Gluten-free -->
<button class="flex items-center gap-md p-md bg-surface-container-low border border-transparent rounded-lg hover:bg-surface-container hover:border-outline-variant transition-all text-left group" onclick="toggleChip(this)">
<div class="w-10 h-10 rounded-full bg-primary-fixed flex items-center justify-center text-primary group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined">eco</span>
</div>
<span class="font-title-md text-title-md flex-1">Gluten-free</span>
<span class="material-symbols-outlined opacity-0 group-[.chip-active]:opacity-100 transition-opacity text-secondary">check_circle</span>
</button>
<!-- Lactose Intolerant -->
<button class="flex items-center gap-md p-md bg-surface-container-low border border-transparent rounded-lg hover:bg-surface-container hover:border-outline-variant transition-all text-left group" onclick="toggleChip(this)">
<div class="w-10 h-10 rounded-full bg-primary-fixed flex items-center justify-center text-primary group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined">water_drop</span>
</div>
<span class="font-title-md text-title-md flex-1">Lactose Intolerant</span>
<span class="material-symbols-outlined opacity-0 group-[.chip-active]:opacity-100 transition-opacity text-secondary">check_circle</span>
</button>
<!-- Vegan -->
<button class="flex items-center gap-md p-md bg-surface-container-low border border-transparent rounded-lg hover:bg-surface-container hover:border-outline-variant transition-all text-left group" onclick="toggleChip(this)">
<div class="w-10 h-10 rounded-full bg-primary-fixed flex items-center justify-center text-primary group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined">nutrition</span>
</div>
<span class="font-title-md text-title-md flex-1">Vegan</span>
<span class="material-symbols-outlined opacity-0 group-[.chip-active]:opacity-100 transition-opacity text-secondary">check_circle</span>
</button>
<!-- Vegetarian -->
<button class="flex items-center gap-md p-md bg-surface-container-low border border-transparent rounded-lg hover:bg-surface-container hover:border-outline-variant transition-all text-left group" onclick="toggleChip(this)">
<div class="w-10 h-10 rounded-full bg-primary-fixed flex items-center justify-center text-primary group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined">spa</span>
</div>
<span class="font-title-md text-title-md flex-1">Vegetarian</span>
<span class="material-symbols-outlined opacity-0 group-[.chip-active]:opacity-100 transition-opacity text-secondary">check_circle</span>
</button>
<!-- Nut Allergy -->
<button class="flex items-center gap-md p-md bg-surface-container-low border border-transparent rounded-lg hover:bg-surface-container hover:border-outline-variant transition-all text-left group" onclick="toggleChip(this)">
<div class="w-10 h-10 rounded-full bg-primary-fixed flex items-center justify-center text-primary group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined">warning</span>
</div>
<span class="font-title-md text-title-md flex-1">Nut Allergy</span>
<span class="material-symbols-outlined opacity-0 group-[.chip-active]:opacity-100 transition-opacity text-secondary">check_circle</span>
</button>
<!-- Shellfish Allergy -->
<button class="flex items-center gap-md p-md bg-surface-container-low border border-transparent rounded-lg hover:bg-surface-container hover:border-outline-variant transition-all text-left group" onclick="toggleChip(this)">
<div class="w-10 h-10 rounded-full bg-primary-fixed flex items-center justify-center text-primary group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined">set_meal</span>
</div>
<span class="font-title-md text-title-md flex-1">Shellfish Allergy</span>
<span class="material-symbols-outlined opacity-0 group-[.chip-active]:opacity-100 transition-opacity text-secondary">check_circle</span>
</button>
</div>
</main>
<!-- Navigation & Progress Footer -->
<footer class="fixed bottom-0 left-0 w-full bg-surface-container/80 backdrop-blur-md px-margin-mobile py-lg z-50 shadow-lg rounded-t-xl">
<div class="max-w-2xl mx-auto space-y-md">
<!-- Progress Bar -->
<div class="flex items-center gap-md">
<div class="flex-1 h-2 bg-surface-container-highest rounded-full overflow-hidden">
<div class="h-full bg-primary transition-all duration-700 ease-out" style="width: 80%;"></div>
</div>
<span class="font-label-sm text-label-sm text-on-surface-variant">80%</span>
</div>
<!-- Action Buttons -->
<div class="flex items-center justify-between gap-md">
<button class="flex-1 h-12 rounded-full font-label-lg text-label-lg text-primary hover:bg-primary-fixed transition-colors active:scale-95 duration-150">
                    Skip
                </button>
<button class="flex-[2] h-12 bg-primary text-on-primary rounded-full font-label-lg text-label-lg shadow-md hover:bg-primary/90 transition-all active:scale-95 duration-150 flex items-center justify-center gap-sm">
                    Next Step
                    <span class="material-symbols-outlined text-[20px]">arrow_forward</span>
</button>
</div>
</div>
</footer>
<!-- Assistant FAB (Only visible on contextual screens, placed for layout preview) -->
<div class="fixed bottom-36 right-4 z-40">
<button class="w-14 h-14 bg-primary-container text-on-primary-container rounded-lg shadow-lg flex items-center justify-center transition-transform hover:scale-110 active:scale-90 duration-200">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 1;">auto_awesome</span>
</button>
</div>
<script>
        function toggleChip(element) {
            element.classList.toggle('chip-active');
            element.classList.toggle('bg-secondary-container');
            element.classList.toggle('border-secondary');
            
            // Add a little bounce animation on selection
            if(element.classList.contains('chip-active')) {
                element.style.transform = 'scale(0.98)';
                setTimeout(() => {
                    element.style.transform = 'scale(1)';
                }, 100);
            }
        }
    </script>
</body></html>

<!-- 引导页 - 健康状况与忌口 -->
<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>AI Smart Recipe - Health Goals Onboarding</title>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<script id="tailwind-config">
      tailwind.config = {
        darkMode: "class",
        theme: {
          extend: {
            "colors": {
                    "tertiary-container": "#c8881f",
                    "surface-bright": "#faf9f8",
                    "on-secondary-fixed-variant": "#005313",
                    "on-surface-variant": "#584238",
                    "on-primary-fixed-variant": "#7b2f00",
                    "secondary-container": "#91f78e",
                    "surface": "#faf9f8",
                    "on-primary": "#ffffff",
                    "inverse-primary": "#ffb694",
                    "on-tertiary-fixed-variant": "#633f00",
                    "on-primary-fixed": "#351000",
                    "on-tertiary-container": "#422800",
                    "on-secondary-fixed": "#002204",
                    "primary-fixed": "#ffdbcc",
                    "surface-container-lowest": "#ffffff",
                    "tertiary-fixed": "#ffddb4",
                    "surface-dim": "#dadad9",
                    "surface-container-low": "#f4f3f2",
                    "outline-variant": "#e0c0b2",
                    "on-tertiary-fixed": "#291800",
                    "surface-container-highest": "#e3e2e1",
                    "secondary-fixed": "#94f990",
                    "primary-fixed-dim": "#ffb694",
                    "error": "#ba1a1a",
                    "inverse-on-surface": "#f1f0f0",
                    "surface-tint": "#a14000",
                    "error-container": "#ffdad6",
                    "tertiary": "#835500",
                    "on-error-container": "#93000a",
                    "surface-container-high": "#e9e8e7",
                    "primary": "#a14000",
                    "on-surface": "#1a1c1c",
                    "inverse-surface": "#2f3130",
                    "on-tertiary": "#ffffff",
                    "on-background": "#1a1c1c",
                    "surface-container": "#eeeeed",
                    "tertiary-fixed-dim": "#ffb954",
                    "on-error": "#ffffff",
                    "on-secondary-container": "#00731e",
                    "outline": "#8c7166",
                    "surface-variant": "#e3e2e1",
                    "on-primary-container": "#521d00",
                    "secondary-fixed-dim": "#78dc77",
                    "background": "#faf9f8",
                    "on-secondary": "#ffffff",
                    "primary-container": "#f26d21",
                    "secondary": "#006e1c"
            },
            "borderRadius": {
                    "DEFAULT": "1rem",
                    "lg": "2rem",
                    "xl": "3rem",
                    "full": "9999px"
            },
            "spacing": {
                    "xs": "4px",
                    "md": "16px",
                    "xl": "32px",
                    "margin-mobile": "16px",
                    "margin-tablet": "24px",
                    "lg": "24px",
                    "margin-desktop": "32px",
                    "gutter": "16px",
                    "sm": "8px",
                    "baseline": "4px"
            },
            "fontFamily": {
                    "label-sm": ["Inter"],
                    "title-md": ["Inter"],
                    "headline-lg-mobile": ["Inter"],
                    "label-lg": ["Inter"],
                    "body-md": ["Inter"],
                    "headline-lg": ["Inter"],
                    "display-lg": ["Inter"],
                    "title-lg": ["Inter"],
                    "body-lg": ["Inter"],
                    "headline-md": ["Inter"]
            },
            "fontSize": {
                    "label-sm": ["11px", {"lineHeight": "16px", "letterSpacing": "0.5px", "fontWeight": "500"}],
                    "title-md": ["16px", {"lineHeight": "24px", "letterSpacing": "0.15px", "fontWeight": "500"}],
                    "headline-lg-mobile": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                    "label-lg": ["14px", {"lineHeight": "20px", "letterSpacing": "0.1px", "fontWeight": "500"}],
                    "body-md": ["14px", {"lineHeight": "20px", "letterSpacing": "0.25px", "fontWeight": "400"}],
                    "headline-lg": ["32px", {"lineHeight": "40px", "fontWeight": "600"}],
                    "display-lg": ["57px", {"lineHeight": "64px", "letterSpacing": "-0.25px", "fontWeight": "700"}],
                    "title-lg": ["22px", {"lineHeight": "28px", "fontWeight": "500"}],
                    "body-lg": ["16px", {"lineHeight": "24px", "letterSpacing": "0.5px", "fontWeight": "400"}],
                    "headline-md": ["28px", {"lineHeight": "36px", "fontWeight": "600"}]
            }
          },
        },
      }
    </script>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        .goal-card-active {
            @apply border-primary bg-primary-fixed ring-1 ring-primary;
        }
        .animate-float {
            animation: float 6s ease-in-out infinite;
        }
        @keyframes float {
            0%, 100% { transform: translateY(0); }
            50% { transform: translateY(-10px); }
        }
    </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
  </head>
<body class="bg-surface font-body-md text-on-surface min-h-screen flex flex-col">
<!-- Top Navigation Shell Suppressed as per Destination Rule for Onboarding -->
<header class="w-full px-margin-mobile h-16 flex items-center justify-between">
<button class="p-2 rounded-full hover:bg-surface-variant transition-colors" onclick="history.back()">
<span class="material-symbols-outlined text-on-surface">arrow_back</span>
</button>
<div class="h-1.5 w-32 bg-surface-container-highest rounded-full overflow-hidden">
<div class="h-full bg-primary transition-all duration-700 ease-out" style="width: 60%"></div>
</div>
<div class="w-10"></div> <!-- Spacer for balance -->
</header>
<main class="flex-grow flex flex-col px-margin-mobile pt-sm pb-xl max-w-2xl mx-auto w-full">
<!-- Header Section -->
<div class="mt-lg mb-xl">
<h1 class="font-headline-lg-mobile text-headline-lg-mobile text-on-surface mb-xs">What is your goal?</h1>
<p class="font-body-lg text-body-lg text-on-surface-variant">We'll tailor your meal plan to reach it.</p>
</div>
<!-- Asymmetric/Bento Style Grid for Goals -->
<div class="grid grid-cols-2 gap-md flex-grow">
<!-- Lose Weight -->
<button class="group flex flex-col items-center justify-center p-lg rounded-lg bg-surface-container-low border border-outline-variant hover:border-primary transition-all duration-300 text-center col-span-1 h-48 relative overflow-hidden" onclick="selectGoal(this)">
<div class="absolute inset-0 bg-primary/5 opacity-0 group-hover:opacity-100 transition-opacity"></div>
<div class="mb-md p-md rounded-full bg-primary-fixed text-primary group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined scale-125" style="font-variation-settings: 'FILL' 1;">monitor_weight</span>
</div>
<span class="font-title-md text-title-md text-on-surface">Lose Weight</span>
</button>
<!-- Build Muscle -->
<button class="group flex flex-col items-center justify-center p-lg rounded-lg bg-surface-container-low border border-outline-variant hover:border-primary transition-all duration-300 text-center col-span-1 h-48 relative overflow-hidden" onclick="selectGoal(this)">
<div class="absolute inset-0 bg-primary/5 opacity-0 group-hover:opacity-100 transition-opacity"></div>
<div class="mb-md p-md rounded-full bg-secondary-fixed text-secondary group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined scale-125" style="font-variation-settings: 'FILL' 1;">fitness_center</span>
</div>
<span class="font-title-md text-title-md text-on-surface">Build Muscle</span>
</button>
<!-- Maintain Weight -->
<button class="group flex flex-col items-center justify-center p-lg rounded-lg bg-surface-container-low border border-outline-variant hover:border-primary transition-all duration-300 text-center col-span-1 h-48 relative overflow-hidden" onclick="selectGoal(this)">
<div class="absolute inset-0 bg-primary/5 opacity-0 group-hover:opacity-100 transition-opacity"></div>
<div class="mb-md p-md rounded-full bg-tertiary-fixed text-tertiary group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined scale-125" style="font-variation-settings: 'FILL' 1;">balance</span>
</div>
<span class="font-title-md text-title-md text-on-surface">Maintain Weight</span>
</button>
<!-- Eat Healthier -->
<button class="group flex flex-col items-center justify-center p-lg rounded-lg bg-surface-container-low border border-outline-variant hover:border-primary transition-all duration-300 text-center col-span-1 h-48 relative overflow-hidden" onclick="selectGoal(this)">
<div class="absolute inset-0 bg-primary/5 opacity-0 group-hover:opacity-100 transition-opacity"></div>
<div class="mb-md p-md rounded-full bg-secondary-container text-on-secondary-container group-hover:scale-110 transition-transform">
<span class="material-symbols-outlined scale-125" style="font-variation-settings: 'FILL' 1;">eco</span>
</div>
<span class="font-title-md text-title-md text-on-surface">Eat Healthier</span>
</button>
</div>
<!-- Visual Element: Tonal Layer Background Graphic -->
<div class="mt-xl h-32 w-full rounded-lg bg-primary-fixed/30 flex items-center justify-center overflow-hidden relative">
<div class="absolute top-0 left-0 w-full h-full opacity-10">
<img alt="Healthy food texture" class="object-cover w-full h-full" data-alt="A macro photography shot of vibrant, fresh organic vegetables including leafy greens, sliced radishes, and orange bell peppers arranged in a serene, artistic pattern. The lighting is bright and diffused, emulating a modern kitchen environment with high-key whites and soft shadows. The visual style is clean, professional, and minimalist, emphasizing health and vitality through a palette of greens, oranges, and earthy tones." src="https://lh3.googleusercontent.com/aida-public/AB6AXuD8jGhDjCaTs1sPsKl4OjunhPB3orQztzU58tMNCyYEczTJwUmo7frlDoA-quD56_fUVgMx56-5JjgPzlzSkSkZAfAJYiGr_xlxKgZ5t72S8jOQjrbrm3TSYXkfWKvsmDW9vRhQROPEZJqjpk8ESgVIjBPJrWDYV5S2mzzuQhLg2TKebbRrGl6p2eJozexysScVrenPNFJJEpbx3UoneqSDX7YvogCuwFIDWxRQCnHazDjOsu4UKLqi5sjrkiJMP9_AHS3TGZ48e3Nw"/>
</div>
<div class="z-10 flex items-center space-x-md px-md">
<span class="material-symbols-outlined text-primary text-[40px] animate-float">psychology_alt</span>
<p class="font-body-md text-on-primary-fixed-variant max-w-[200px]">Our AI sous-chef will suggest meals based on your specific metabolism.</p>
</div>
</div>
</main>
<!-- Fixed Bottom Actions -->
<footer class="p-margin-mobile bg-surface/80 backdrop-blur-md pb-safe">
<div class="max-w-2xl mx-auto flex items-center justify-between gap-md">
<button class="font-label-lg text-label-lg text-on-surface-variant hover:text-on-surface px-lg py-md transition-colors">
                Skip
            </button>
<button class="flex-grow md:flex-grow-0 md:min-w-[160px] bg-primary text-on-primary font-label-lg text-label-lg py-md rounded-full shadow-lg hover:bg-primary/90 active:scale-95 transition-all flex justify-center items-center gap-sm" onclick="window.location.href='#'">
                Next
                <span class="material-symbols-outlined">chevron_right</span>
</button>
</div>
</footer>
<!-- Micro-interaction Script -->
<script>
        function selectGoal(element) {
            // Remove active classes from all
            document.querySelectorAll('button[onclick="selectGoal(this)"]').forEach(btn => {
                btn.classList.remove('border-primary', 'bg-primary-fixed', 'ring-1', 'ring-primary');
                btn.classList.add('bg-surface-container-low', 'border-outline-variant');
            });
            
            // Add active class to selected
            element.classList.remove('bg-surface-container-low', 'border-outline-variant');
            element.classList.add('border-primary', 'bg-primary-fixed', 'ring-1', 'ring-primary');
            
            // Subtle haptic feel (if available)
            if (window.navigator && window.navigator.vibrate) {
                window.navigator.vibrate(10);
            }
        }
    </script>
</body></html>

<!-- 引导页 - 健康目标 -->
<!DOCTYPE html>

<html lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>AI Smart Recipe - Taste Preferences</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<script id="tailwind-config">
      tailwind.config = {
        darkMode: "class",
        theme: {
          extend: {
            "colors": {
                    "tertiary-container": "#c8881f",
                    "surface-bright": "#faf9f8",
                    "on-secondary-fixed-variant": "#005313",
                    "on-surface-variant": "#584238",
                    "on-primary-fixed-variant": "#7b2f00",
                    "secondary-container": "#91f78e",
                    "surface": "#faf9f8",
                    "on-primary": "#ffffff",
                    "inverse-primary": "#ffb694",
                    "on-tertiary-fixed-variant": "#633f00",
                    "on-primary-fixed": "#351000",
                    "on-tertiary-container": "#422800",
                    "on-secondary-fixed": "#002204",
                    "primary-fixed": "#ffdbcc",
                    "surface-container-lowest": "#ffffff",
                    "tertiary-fixed": "#ffddb4",
                    "surface-dim": "#dadad9",
                    "surface-container-low": "#f4f3f2",
                    "outline-variant": "#e0c0b2",
                    "on-tertiary-fixed": "#291800",
                    "surface-container-highest": "#e3e2e1",
                    "secondary-fixed": "#94f990",
                    "primary-fixed-dim": "#ffb694",
                    "error": "#ba1a1a",
                    "inverse-on-surface": "#f1f0f0",
                    "surface-tint": "#a14000",
                    "error-container": "#ffdad6",
                    "tertiary": "#835500",
                    "on-error-container": "#93000a",
                    "surface-container-high": "#e9e8e7",
                    "primary": "#a14000",
                    "on-surface": "#1a1c1c",
                    "inverse-surface": "#2f3130",
                    "on-tertiary": "#ffffff",
                    "on-background": "#1a1c1c",
                    "surface-container": "#eeeeed",
                    "tertiary-fixed-dim": "#ffb954",
                    "on-error": "#ffffff",
                    "on-secondary-container": "#00731e",
                    "outline": "#8c7166",
                    "surface-variant": "#e3e2e1",
                    "on-primary-container": "#521d00",
                    "secondary-fixed-dim": "#78dc77",
                    "background": "#faf9f8",
                    "on-secondary": "#ffffff",
                    "primary-container": "#f26d21",
                    "secondary": "#006e1c"
            },
            "borderRadius": {
                    "DEFAULT": "1rem",
                    "lg": "2rem",
                    "xl": "3rem",
                    "full": "9999px"
            },
            "spacing": {
                    "xs": "4px",
                    "md": "16px",
                    "xl": "32px",
                    "margin-mobile": "16px",
                    "margin-tablet": "24px",
                    "lg": "24px",
                    "margin-desktop": "32px",
                    "gutter": "16px",
                    "sm": "8px",
                    "baseline": "4px"
            },
            "fontFamily": {
                    "label-sm": ["Inter"],
                    "title-md": ["Inter"],
                    "headline-lg-mobile": ["Inter"],
                    "label-lg": ["Inter"],
                    "body-md": ["Inter"],
                    "headline-lg": ["Inter"],
                    "display-lg": ["Inter"],
                    "title-lg": ["Inter"],
                    "body-lg": ["Inter"],
                    "headline-md": ["Inter"]
            },
            "fontSize": {
                    "label-sm": ["11px", {"lineHeight": "16px", "letterSpacing": "0.5px", "fontWeight": "500"}],
                    "title-md": ["16px", {"lineHeight": "24px", "letterSpacing": "0.15px", "fontWeight": "500"}],
                    "headline-lg-mobile": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                    "label-lg": ["14px", {"lineHeight": "20px", "letterSpacing": "0.1px", "fontWeight": "500"}],
                    "body-md": ["14px", {"lineHeight": "20px", "letterSpacing": "0.25px", "fontWeight": "400"}],
                    "headline-lg": ["32px", {"lineHeight": "40px", "fontWeight": "600"}],
                    "display-lg": ["57px", {"lineHeight": "64px", "letterSpacing": "-0.25px", "fontWeight": "700"}],
                    "title-lg": ["22px", {"lineHeight": "28px", "fontWeight": "500"}],
                    "body-lg": ["16px", {"lineHeight": "24px", "letterSpacing": "0.5px", "fontWeight": "400"}],
                    "headline-md": ["28px", {"lineHeight": "36px", "fontWeight": "600"}]
            }
          },
        },
      }
    </script>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        .bento-card-hover {
            transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
        }
        .bento-card-hover:active {
            transform: scale(0.97);
        }
        .selected-ring {
            box-shadow: 0 0 0 4px #f26d21;
        }
    </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
  </head>
<body class="bg-surface text-on-surface font-body-md min-h-screen flex flex-col">
<!-- Top Navigation Anchor -->
<header class="bg-surface dark:bg-on-surface flex justify-between items-center w-full px-margin-mobile h-16 fixed top-0 z-50">
<div class="flex items-center gap-3">
<span class="material-symbols-outlined text-primary dark:text-primary-fixed-dim">restaurant_menu</span>
<h1 class="font-headline-md text-headline-md-mobile font-semibold text-primary dark:text-primary-fixed-dim tracking-tight">AI Smart Recipe</h1>
</div>
<button class="p-2 hover:bg-surface-variant/50 dark:hover:bg-surface-variant/20 rounded-full transition-colors duration-200">
<span class="material-symbols-outlined text-on-surface-variant">help_outline</span>
</button>
</header>
<!-- Main Content Canvas -->
<main class="flex-grow pt-24 pb-32 px-margin-mobile max-w-2xl mx-auto w-full">
<!-- Header Section -->
<div class="mb-xl text-center">
<h2 class="font-headline-lg-mobile text-headline-lg-mobile text-on-surface mb-sm">What do you love to eat?</h2>
<p class="font-body-lg text-body-lg text-on-surface-variant">Help us find recipes you'll actually enjoy.</p>
</div>
<!-- Bento Grid Selection -->
<div class="grid grid-cols-2 md:grid-cols-3 gap-gutter">
<!-- 1. Spicy -->
<button class="group relative overflow-hidden rounded-lg bg-surface-container-low bento-card-hover flex flex-col aspect-square border-2 border-transparent" onclick="toggleSelect(this)">
<div class="flex-grow relative overflow-hidden">
<img class="w-full h-full object-cover" data-alt="A macro food photograph of vibrant red chili peppers and spicy Thai curry in a minimalist ceramic bowl. The lighting is bright and warm, emphasizing the rich textures and intense primary orange colors of the dish. The style is clean, modern, and culinary serene, set against an off-white background." src="https://lh3.googleusercontent.com/aida-public/AB6AXuCpZAhVJhCmdHvZjw4Wnedka-EPD6eJHk1FP30S9fSyM_Z75nFAcrOorZ5qdt5zHR3_K4EXRdXY2dwAsBbAheuibzTK2cbe5aW3dkz1eaCOclcugR7o9g7bwAIr35bpn-PwHKR19J6C8fKaFQ272CrQlhZR9uE1JlLh1GSM-_Yphs-SO4B-YkvgHHlfpJIPPQqzF6CaVg2X7peETyx3yzh7Xt4WNHL9anjcD-52kiaulYpTjce_5X9nETef9UZf8W41qHcWXVrcjUCz"/>
<div class="absolute inset-0 bg-gradient-to-t from-on-surface/60 to-transparent"></div>
</div>
<div class="p-md text-left absolute bottom-0 w-full">
<span class="font-title-md text-title-md text-white">Spicy</span>
</div>
<div class="absolute top-2 right-2 opacity-0 group-[.selected]:opacity-100 transition-opacity">
<div class="bg-primary text-on-primary rounded-full p-1">
<span class="material-symbols-outlined text-[20px]" style="font-variation-settings: 'FILL' 1;">check_circle</span>
</div>
</div>
</button>
<!-- 2. Sweet -->
<button class="group relative overflow-hidden rounded-lg bg-surface-container-low bento-card-hover flex flex-col aspect-square border-2 border-transparent" onclick="toggleSelect(this)">
<div class="flex-grow relative overflow-hidden">
<img class="w-full h-full object-cover" data-alt="A professional high-key photograph of a fresh berry tart with honey drizzle on a soft white marble surface. Soft diffused morning light creates a peaceful, serene atmosphere. The visual style is minimalist and elegant, highlighting the natural vitality green of mint garnish and deep berry tones." src="https://lh3.googleusercontent.com/aida-public/AB6AXuACxE-ZR7v_JbpwZLJDviB-i2IuOftKXa0-u3NMvoIGNkWMwERBc-d9JnFX-OO1oojLDtWEsYeh_nkxczrnEOtBghMKewM6QHiiQ7l3GRkM6tBmCwCVaa0wSsO5V7cXlDQIKPTIlRbu3SBW9btHzc3RxMvGiSCIrr6AxRHSepMelIm62nA7Gt0EoHAY2VFAZijz1osSepFffg35SFFiZgG4UQkfvoYu55azfc2PIW9SyKd4j3pEmW4dR_zevmI1g1nHVwQExl0gR1UX"/>
<div class="absolute inset-0 bg-gradient-to-t from-on-surface/60 to-transparent"></div>
</div>
<div class="p-md text-left absolute bottom-0 w-full">
<span class="font-title-md text-title-md text-white">Sweet</span>
</div>
<div class="absolute top-2 right-2 opacity-0 group-[.selected]:opacity-100 transition-opacity">
<div class="bg-primary text-on-primary rounded-full p-1">
<span class="material-symbols-outlined text-[20px]" style="font-variation-settings: 'FILL' 1;">check_circle</span>
</div>
</div>
</button>
<!-- 3. Savory -->
<button class="group relative overflow-hidden rounded-lg bg-surface-container-low bento-card-hover flex flex-col aspect-square border-2 border-transparent" onclick="toggleSelect(this)">
<div class="flex-grow relative overflow-hidden">
<img class="w-full h-full object-cover" data-alt="A delicious savory slow-cooked beef brisket garnished with rosemary on a minimalist off-white plate. The mood is cozy and grounded, lit with warm overhead kitchen lighting that accentuates the rich textures. The composition is clean and modern, following the culinary serenity aesthetic with balanced tones." src="https://lh3.googleusercontent.com/aida-public/AB6AXuD7TxCNWw9jKQh0hGb-nC4Dh8ugBq6bxyTH_BA51tYF-E43R9H_7kv2aMhTLhX9DvJ7RJ4D-oJ6L_yfCVLLi-CM74Qysux81VlJuBGBke6npiYk8Pa6NFLqWQGH-Zb7lsAlZiCnHVC34EiNRcWRW7BeYr6NEEHP5irBdk4s4G5F_ydxjlyA8Wjwbh2Sn0oEhfDNNtO4gFgW3hnjfnEtMkLQiOLj2blEL-EGWWFIRJ1MecHDvSymfySbnMkw7TJZ3ti2qSOBuhgeLLja"/>
<div class="absolute inset-0 bg-gradient-to-t from-on-surface/60 to-transparent"></div>
</div>
<div class="p-md text-left absolute bottom-0 w-full">
<span class="font-title-md text-title-md text-white">Savory</span>
</div>
<div class="absolute top-2 right-2 opacity-0 group-[.selected]:opacity-100 transition-opacity">
<div class="bg-primary text-on-primary rounded-full p-1">
<span class="material-symbols-outlined text-[20px]" style="font-variation-settings: 'FILL' 1;">check_circle</span>
</div>
</div>
</button>
<!-- 4. Light/Fresh -->
<button class="group relative overflow-hidden rounded-lg bg-surface-container-low bento-card-hover flex flex-col aspect-square border-2 border-transparent" onclick="toggleSelect(this)">
<div class="flex-grow relative overflow-hidden">
<img class="w-full h-full object-cover" data-alt="An overhead flat-lay of a vibrant Mediterranean Buddha bowl with avocado, greens, and vibrant vegetables. The lighting is crisp and airy, evoking a sense of healthy living and vitality. The palette emphasizes fresh greens and earthy oranges against a clean white surface for a minimalist corporate look." src="https://lh3.googleusercontent.com/aida-public/AB6AXuDs2G0SpQ-Fx_YkihcLM1D0hYYoraCyCU493aPW8FS-TEFhOScoPccr1jVpPA9NNh7KtegU0Xq1MUFKbE5UlDPK1pWT3rTi0xvM1X8tO9umlDthK5H2iFjlbqtLXdGmQO0RBbKYjMBGNxaIM-oaEhaXQe9_JD-bmsZJCvSdoUQimCAoOUTAJtYdRmmkTN1rjZdKj4cH57L5q1HW5lb95ycDAzSDsNw2UrnL3XlDUDisM1eVNY3avn8gp62r66HcuOJzeOhTg1GQOpbY"/>
<div class="absolute inset-0 bg-gradient-to-t from-on-surface/60 to-transparent"></div>
</div>
<div class="p-md text-left absolute bottom-0 w-full">
<span class="font-title-md text-title-md text-white">Light/Fresh</span>
</div>
<div class="absolute top-2 right-2 opacity-0 group-[.selected]:opacity-100 transition-opacity">
<div class="bg-primary text-on-primary rounded-full p-1">
<span class="material-symbols-outlined text-[20px]" style="font-variation-settings: 'FILL' 1;">check_circle</span>
</div>
</div>
</button>
<!-- 5. Asian -->
<button class="group relative overflow-hidden rounded-lg bg-surface-container-low bento-card-hover flex flex-col aspect-square border-2 border-transparent" onclick="toggleSelect(this)">
<div class="flex-grow relative overflow-hidden">
<img class="w-full h-full object-cover" data-alt="A minimalist bowl of steaming Japanese ramen with artfully arranged ingredients, captured with a professional shallow depth of field. The background is a soft, warm off-white, and the lighting highlights the intricate details of the noodles and broth. The overall aesthetic is serene, professional, and sophisticated." src="https://lh3.googleusercontent.com/aida-public/AB6AXuCf1H5zo3TNUCgXS9onfmf-avgHXcnuSPJP8GxNATvFTx5hRAFCDyTnzTVC7ZTlg-8F8Wkh4-N-_aWWusRcJdYID-ooNybRs6EXI7cE9VmGfgvy03oUdOccL4tNqQx4kVJPSy55DP_RqOzdCKpcV13_0NLXNOJxL0_L0hIiT1fsA3vakZjz4SNYSZFgxPCnGjppP1YE8ye3x0bKnAJ349mgotfFl1H1ibx_Tam45WopyDgmMw7AfHuISI8x64-BeVGwoVfJBFYxJKF0"/>
<div class="absolute inset-0 bg-gradient-to-t from-on-surface/60 to-transparent"></div>
</div>
<div class="p-md text-left absolute bottom-0 w-full">
<span class="font-title-md text-title-md text-white">Asian</span>
</div>
<div class="absolute top-2 right-2 opacity-0 group-[.selected]:opacity-100 transition-opacity">
<div class="bg-primary text-on-primary rounded-full p-1">
<span class="material-symbols-outlined text-[20px]" style="font-variation-settings: 'FILL' 1;">check_circle</span>
</div>
</div>
</button>
<!-- 6. Western -->
<button class="group relative overflow-hidden rounded-lg bg-surface-container-low bento-card-hover flex flex-col aspect-square border-2 border-transparent" onclick="toggleSelect(this)">
<div class="flex-grow relative overflow-hidden">
<img class="w-full h-full object-cover" data-alt="A gourmet classic cheeseburger with fresh lettuce and heirloom tomatoes, presented in a clean, minimalist style. High-quality food photography with a focus on vibrant colors and appetizing textures. The scene is bright and professional, utilizing a soft-focus background that keeps the focus on the food." src="https://lh3.googleusercontent.com/aida-public/AB6AXuAq8JX6zpk0bQevxvvEO8wz9lVkJS-EQXKqjqGpznKO8h2ufHu356HAh5UxxIvYeUKXH49ZEDXHp_G4tY6YAeMPo23EQotBgwfY02eILL3O4eWMmj7TuEXbB7pxAEnk67LxaKrk4AqY2HqneRQwVdlWZVWlAjGDb26N2UcV2QnI62IKA__zHqY2-2AFJjzBIm84SiWQju7MSjtNUhSiFvN3ZXQdQbz9SS9qFlHknUKOvEy7p-FMjfDEQNdqIDiU_K8HhW5hvVNb5P35"/>
<div class="absolute inset-0 bg-gradient-to-t from-on-surface/60 to-transparent"></div>
</div>
<div class="p-md text-left absolute bottom-0 w-full">
<span class="font-title-md text-title-md text-white">Western</span>
</div>
<div class="absolute top-2 right-2 opacity-0 group-[.selected]:opacity-100 transition-opacity">
<div class="bg-primary text-on-primary rounded-full p-1">
<span class="material-symbols-outlined text-[20px]" style="font-variation-settings: 'FILL' 1;">check_circle</span>
</div>
</div>
</button>
<!-- 7. Mediterranean (Spanning full width on mobile if odd number, or just 3rd col) -->
<button class="group relative overflow-hidden rounded-lg bg-surface-container-low bento-card-hover flex flex-col aspect-square border-2 border-transparent col-span-2 md:col-span-1" onclick="toggleSelect(this)">
<div class="flex-grow relative overflow-hidden">
<img class="w-full h-full object-cover" data-alt="A beautiful spread of Mediterranean mezze including hummus, olives, and pita bread, arranged with geometric precision on a light stone surface. The lighting is natural and diffused, creating a serene and inviting atmosphere. The palette is dominated by warm earth tones and primary orange accents." src="https://lh3.googleusercontent.com/aida-public/AB6AXuA7gxdsBnyxEpBcfWfFEia8f3sIagudBmI8huY75R1Ya_0Kf-GXzTuXIRcKRG_DNKvY44XihJUckFbGOoZqlyCw2eiTJjJLLcyijNx7MtEbG0GyWNyoEcLD6i-Bq1E3e-_jZ6C4gnl68L1UqdDSuONBWdSSlchZRciskkZ0zXHgDi8JP07D25JGg8Ng2Fi-9V9Ql0Wy7SrMBiKt_kBn-906YdXRzu5-2XNYo3n5gqhVnJYi-5_jQ9xYJpS26vU6jngW3GuakunGyoay"/>
<div class="absolute inset-0 bg-gradient-to-t from-on-surface/60 to-transparent"></div>
</div>
<div class="p-md text-left absolute bottom-0 w-full">
<span class="font-title-md text-title-md text-white">Mediterranean</span>
</div>
<div class="absolute top-2 right-2 opacity-0 group-[.selected]:opacity-100 transition-opacity">
<div class="bg-primary text-on-primary rounded-full p-1">
<span class="material-symbols-outlined text-[20px]" style="font-variation-settings: 'FILL' 1;">check_circle</span>
</div>
</div>
</button>
</div>
</main>
<!-- Onboarding Footer -->
<footer class="fixed bottom-0 left-0 w-full bg-surface-container/80 backdrop-blur-md px-margin-mobile py-lg z-50 shadow-[0_-4px_24px_rgba(0,0,0,0.05)]">
<div class="max-w-2xl mx-auto flex flex-col gap-md">
<!-- Progress Bar (100%) -->
<div class="w-full bg-surface-variant h-1.5 rounded-full overflow-hidden">
<div class="bg-primary h-full w-full transition-all duration-1000 ease-out"></div>
</div>
<div class="flex justify-between items-center">
<button class="font-label-lg text-label-lg text-on-surface-variant hover:text-on-surface px-md py-sm transition-colors">
                    Skip
                </button>
<button class="bg-primary text-on-primary font-title-md text-title-md px-xl py-md rounded-full shadow-lg active:scale-95 transition-transform duration-150 flex items-center gap-2" onclick="window.location.reload()">
                    Get Started
                    <span class="material-symbols-outlined">arrow_forward</span>
</button>
</div>
</div>
</footer>
<script>
        function toggleSelect(element) {
            element.classList.toggle('selected');
            if (element.classList.contains('selected')) {
                element.classList.add('border-primary');
                element.classList.remove('border-transparent');
                // Subtle haptic feel
                element.style.transform = 'scale(0.98)';
                setTimeout(() => element.style.transform = '', 100);
            } else {
                element.classList.remove('border-primary');
                element.classList.add('border-transparent');
            }
        }

        // Add some atmospheric micro-interactions
        document.querySelectorAll('button').forEach(btn => {
            btn.addEventListener('mousedown', () => {
                btn.classList.add('scale-95');
            });
            btn.addEventListener('mouseup', () => {
                btn.classList.remove('scale-95');
            });
            btn.addEventListener('mouseleave', () => {
                btn.classList.remove('scale-95');
            });
        });
    </script>
</body></html>

<!-- 引导页 - 口味偏好 -->
<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>AI Smart Recipe - Meal History</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<script id="tailwind-config">
        tailwind.config = {
            darkMode: "class",
            theme: {
                extend: {
                    "colors": {
                        "surface-container": "#eeeeed",
                        "surface-container-low": "#f4f3f2",
                        "inverse-surface": "#2f3130",
                        "outline-variant": "#e0c0b2",
                        "surface-variant": "#e3e2e1",
                        "inverse-on-surface": "#f1f0f0",
                        "secondary": "#006e1c",
                        "error": "#ba1a1a",
                        "tertiary-fixed": "#ffddb4",
                        "error-container": "#ffdad6",
                        "on-primary": "#ffffff",
                        "primary": "#a14000",
                        "inverse-primary": "#ffb694",
                        "surface-container-high": "#e9e8e7",
                        "on-secondary-fixed-variant": "#005313",
                        "on-primary-fixed": "#351000",
                        "tertiary-fixed-dim": "#ffb954",
                        "primary-fixed-dim": "#ffb694",
                        "surface-container-lowest": "#ffffff",
                        "on-secondary-container": "#00731e",
                        "secondary-fixed": "#94f990",
                        "surface-dim": "#dadad9",
                        "primary-container": "#f26d21",
                        "surface-container-highest": "#e3e2e1",
                        "primary-fixed": "#ffdbcc",
                        "on-secondary": "#ffffff",
                        "on-primary-container": "#521d00",
                        "surface": "#faf9f8",
                        "on-surface-variant": "#584238",
                        "on-tertiary": "#ffffff",
                        "on-error": "#ffffff",
                        "secondary-fixed-dim": "#78dc77",
                        "on-tertiary-fixed": "#291800",
                        "secondary-container": "#91f78e",
                        "surface-tint": "#a14000",
                        "tertiary-container": "#c8881f",
                        "on-primary-fixed-variant": "#7b2f00",
                        "background": "#faf9f8",
                        "outline": "#8c7166",
                        "on-error-container": "#93000a",
                        "on-tertiary-fixed-variant": "#633f00",
                        "on-secondary-fixed": "#002204",
                        "on-tertiary-container": "#422800",
                        "surface-bright": "#faf9f8",
                        "on-surface": "#1a1c1c",
                        "tertiary": "#835500",
                        "on-background": "#1a1c1c"
                    },
                    "borderRadius": {
                        "DEFAULT": "1rem",
                        "lg": "2rem",
                        "xl": "3rem",
                        "full": "9999px"
                    },
                    "spacing": {
                        "xl": "32px",
                        "lg": "24px",
                        "margin-desktop": "32px",
                        "baseline": "4px",
                        "gutter": "16px",
                        "md": "16px",
                        "xs": "4px",
                        "margin-tablet": "24px",
                        "margin-mobile": "16px",
                        "sm": "8px"
                    },
                    "fontFamily": {
                        "headline-lg": ["Inter"],
                        "display-lg": ["Inter"],
                        "label-sm": ["Inter"],
                        "body-md": ["Inter"],
                        "title-md": ["Inter"],
                        "headline-md": ["Inter"],
                        "label-lg": ["Inter"],
                        "headline-lg-mobile": ["Inter"],
                        "title-lg": ["Inter"],
                        "body-lg": ["Inter"]
                    },
                    "fontSize": {
                        "headline-lg": ["32px", {"lineHeight": "40px", "fontWeight": "600"}],
                        "display-lg": ["57px", {"lineHeight": "64px", "letterSpacing": "-0.25px", "fontWeight": "700"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "letterSpacing": "0.5px", "fontWeight": "500"}],
                        "body-md": ["14px", {"lineHeight": "20px", "letterSpacing": "0.25px", "fontWeight": "400"}],
                        "title-md": ["16px", {"lineHeight": "24px", "letterSpacing": "0.15px", "fontWeight": "500"}],
                        "headline-md": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                        "label-lg": ["14px", {"lineHeight": "20px", "letterSpacing": "0.1px", "fontWeight": "500"}],
                        "headline-lg-mobile": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                        "title-lg": ["22px", {"lineHeight": "28px", "fontWeight": "500"}],
                        "body-lg": ["16px", {"lineHeight": "24px", "letterSpacing": "0.5px", "fontWeight": "400"}]
                    }
                },
            },
        }
    </script>
<style>
        body { font-family: 'Inter', sans-serif; }
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
            display: inline-block;
            vertical-align: middle;
        }
        .chart-container {
            position: relative;
            height: 180px;
            width: 100%;
        }
        .expandable-content {
            max-height: 0;
            overflow: hidden;
            transition: max-height 0.3s ease-out;
        }
        .expanded .expandable-content {
            max-height: 500px;
        }
        .expanded .chevron {
            transform: rotate(180deg);
        }
    </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
</head>
<body class="bg-surface text-on-surface min-h-screen pb-32">
<!-- TopAppBar -->
<header class="bg-surface dark:bg-on-surface flex justify-between items-center w-full px-margin-mobile h-16 fixed top-0 z-40">
<div class="flex items-center gap-3">
<div class="w-8 h-8 rounded-full overflow-hidden bg-primary-container/20 flex items-center justify-center">
<img alt="User profile picture" class="w-full h-full object-cover" data-alt="A clean, professional headshot of a person with a friendly expression. The lighting is bright and airy, reflecting a modern corporate aesthetic. The background is a soft, out-of-focus interior with neutral off-white tones, maintaining the culinary serenity and minimalist brand identity of the app." src="https://lh3.googleusercontent.com/aida-public/AB6AXuCVFqj3KAeHEPQwMKXJ9D8bA4sdWWTbgKBLucMK8JF4JDw0Ydro_Fw0e3W8TBzqQ1HfY7MCa2towTziR-LQ0TAf3uct-QZwHLqwEWSt2CsH8f9rg2hZkn13PXx9uGxz2yy6vHQLnetsdBp55tsCSPtDREbzNez6470wD1wZk6EDvfK21KFoebUkWz0Qe_BLZMLXAQuY6GvRwPbYIj3HjclPKjmzc8hdHgbMjd6F6h54ViZSy5yDmNIZcdbkvXy01k8dW6xjlq3tHMLY"/>
</div>
<h1 class="font-headline-md text-headline-md-mobile font-semibold text-primary dark:text-primary-fixed-dim">AI Smart Recipe</h1>
</div>
<button class="p-2 text-on-surface-variant dark:text-surface-variant hover:bg-surface-variant/50 dark:hover:bg-surface-variant/20 transition-colors duration-200 rounded-full">
<span class="material-symbols-outlined">calendar_today</span>
</button>
</header>
<main class="pt-20 px-4 max-w-2xl mx-auto">
<!-- Weekly Calorie Trend Section -->
<section class="mb-lg">
<h2 class="font-title-lg text-title-lg mb-4 px-2">Weekly Performance</h2>
<div class="bg-surface-container-low rounded-lg p-6 border border-outline-variant/30">
<div class="flex justify-between items-end mb-6">
<div>
<p class="font-label-sm text-label-sm text-on-surface-variant uppercase tracking-wider">Avg Daily Intake</p>
<p class="font-headline-lg text-headline-lg text-primary">2,140 kcal</p>
</div>
<div class="text-right">
<p class="font-label-sm text-label-sm text-secondary font-semibold">+4% vs last week</p>
</div>
</div>
<div class="chart-container">
<svg class="w-full h-full" preserveaspectratio="none" viewbox="0 0 400 150">
<!-- Grid Lines -->
<line class="text-outline-variant/20" stroke="currentColor" stroke-dasharray="4" x1="0" x2="400" y1="120" y2="120"></line>
<line class="text-outline-variant/20" stroke="currentColor" stroke-dasharray="4" x1="0" x2="400" y1="80" y2="80"></line>
<line class="text-outline-variant/20" stroke="currentColor" stroke-dasharray="4" x1="0" x2="400" y1="40" y2="40"></line>
<!-- Area Fill -->
<path class="fill-primary/5" d="M0,100 L66,120 L132,70 L198,90 L264,40 L330,60 L400,30 L400,150 L0,150 Z"></path>
<!-- Line Chart -->
<path class="text-primary-container" d="M0,100 L66,120 L132,70 L198,90 L264,40 L330,60 L400,30" fill="none" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="3"></path>
<!-- Data Points -->
<circle class="fill-primary" cx="0" cy="100" r="4"></circle>
<circle class="fill-primary" cx="66" cy="120" r="4"></circle>
<circle class="fill-primary" cx="132" cy="70" r="4"></circle>
<circle class="fill-primary" cx="198" cy="90" r="4"></circle>
<circle class="fill-primary" cx="264" cy="40" r="4"></circle>
<circle class="fill-primary" cx="330" cy="60" r="4"></circle>
<circle class="fill-primary" cx="400" cy="30" r="4"></circle>
</svg>
<div class="flex justify-between mt-2 font-label-sm text-label-sm text-on-surface-variant">
<span>Mon</span>
<span>Tue</span>
<span>Wed</span>
<span>Thu</span>
<span>Fri</span>
<span>Sat</span>
<span>Sun</span>
</div>
</div>
</div>
</section>
<!-- History List -->
<section class="space-y-4">
<h2 class="font-title-lg text-title-lg mb-2 px-2">Recent Logs</h2>
<!-- Day Item: Today -->
<div class="day-card group border-b border-outline-variant/20 overflow-hidden transition-all duration-300 expanded">
<button class="w-full py-4 flex items-center justify-between px-2 hover:bg-surface-container-high/50 rounded-lg transition-colors" onclick="toggleExpand(this)">
<div class="flex items-center gap-4">
<div class="w-12 h-12 rounded-full bg-secondary-container flex flex-col items-center justify-center">
<span class="font-label-sm text-label-sm text-on-secondary-container">Oct</span>
<span class="font-title-md text-title-md font-bold text-on-secondary-container">24</span>
</div>
<div class="text-left">
<p class="font-title-md text-title-md font-semibold">Today, Thursday</p>
<p class="font-body-md text-body-md text-on-surface-variant">2,250 kcal total</p>
</div>
</div>
<span class="material-symbols-outlined chevron transition-transform text-on-surface-variant">expand_more</span>
</button>
<div class="expandable-content"><div class="p-4 space-y-3"><!-- Breakfast --><div class="flex items-center gap-4 bg-surface-container-highest/30 p-3 rounded-lg"><img alt="Breakfast" class="w-16 h-16 rounded-md object-cover" src="https://lh3.googleusercontent.com/aida-public/AB6AXuB-d63Rylpwja3G35z9iuFxOBf8z5CWXF9Dimp4fz47PsiiyyNOyaQmyqcA_J2kye60IlLflliMBMfMDV3fXAZgy1_Y3In40vPiSjP6mvQMca9GzzV737jkxJw3T0BjLD0vHPnzN4qjF_n67UdyNymLzuP0pOspok2JEIZdldR3XqzxjA5Iob_TAi1SF-V_vRTswFZ8zFs_SfquTO4cEhWhmJyiLPbCDweTmy1MZmgNHNU_D0PqAUejdT8OzxiREKl4Hfb3Kci1D2Gv"/><div class="flex-1"><div class="flex justify-between items-start"><div class="flex flex-col"><p class="font-label-lg text-label-lg font-bold text-primary">Breakfast</p><p class="font-body-md text-body-md">Oatmeal with Blueberries</p></div><span class="material-symbols-outlined text-secondary">check_circle</span></div><div class="flex justify-between mt-1"><p class="font-label-sm text-label-sm text-secondary">350 kcal</p><span class="font-label-sm text-label-sm text-on-surface-variant">08:30 AM</span></div></div></div><!-- Lunch --><div class="flex items-center gap-4 bg-surface-container-highest/30 p-3 rounded-lg"><img alt="Lunch" class="w-16 h-16 rounded-md object-cover" src="https://lh3.googleusercontent.com/aida-public/AB6AXuAAUr_3QmC066Mzsq4iX9qQDyJwCvY93bqSskPMa-mhjOKOELdIuAqZHsPn5L3X501vnV9jm_MEMYFxUvL27fg1MvaScY_KeF1NMtkGPAQmlHsCl7BIUVIhJtVHzDhUbHy2oh8tWCx3GvulCh1exf0zILyZVOoTQqu0GqvCmLyq-PfUg6PcjoEh_P22T-cK5EKEQXQftGKK_xJQO2l2K44EIp6b4LU8p1LpvPjFAiq7Wa5BUTX_BpL9pGA5D2pf25KfQrO_5UdxnNwl"/><div class="flex-1"><div class="flex justify-between items-start"><div class="flex flex-col"><p class="font-label-lg text-label-lg font-bold text-primary">Lunch</p><p class="font-body-md text-body-md">Quinoa Greek Salad</p></div><span class="material-symbols-outlined text-secondary">check_circle</span></div><div class="flex justify-between mt-1"><p class="font-label-sm text-label-sm text-secondary">680 kcal</p><span class="font-label-sm text-label-sm text-on-surface-variant">01:15 PM</span></div></div></div><!-- Dinner --><div class="flex items-center gap-4 bg-surface-container-highest/30 p-3 rounded-lg"><img alt="Dinner" class="w-16 h-16 rounded-md object-cover" src="https://lh3.googleusercontent.com/aida-public/AB6AXuAwBnMzcWMguE6UHFrl8cS03Iz85u1-hhQfkpxRWEWlqGgYCLksGatodOKkxPckitVhFpzYkrkS7AAp9GShvbNdOyNstyXHAEbPRUSM5fdDdFvIFO738qxukwS_bPcY1YNfx31m5bghLHL-sx4PFRPNIduY9iTgHayyCBRaUU-U08LY1OJsDuMwoCnHSivmfFMDmFe9bHZE3WzVkISHZ0IZHcPQ8dUb4OoyYMbKwTYXgKSnMwDQzZ60Ngg7G2MgZKHCgCyUwMA8nKNc"/><div class="flex-1"><div class="flex justify-between items-start"><div class="flex flex-col"><p class="font-label-lg text-label-lg font-bold text-primary">Dinner</p><p class="font-body-md text-body-md">Honey Glazed Salmon</p></div><span class="material-symbols-outlined text-secondary">check_circle</span></div><div class="flex justify-between mt-1"><p class="font-label-sm text-label-sm text-secondary">1,150 kcal</p><span class="font-label-sm text-label-sm text-on-surface-variant">07:45 PM</span></div></div></div></div></div>
</div>
<!-- Day Item: Yesterday -->
<div class="day-card group border-b border-outline-variant/20 overflow-hidden transition-all duration-300">
<button class="w-full py-4 flex items-center justify-between px-2 hover:bg-surface-container-high/50 rounded-lg transition-colors" onclick="toggleExpand(this)">
<div class="flex items-center gap-4">
<div class="w-12 h-12 rounded-full bg-surface-container-high flex flex-col items-center justify-center">
<span class="font-label-sm text-label-sm text-on-surface-variant">Oct</span>
<span class="font-title-md text-title-md font-bold text-on-surface">23</span>
</div>
<div class="text-left">
<p class="font-title-md text-title-md font-semibold">Yesterday, Wednesday</p>
<p class="font-body-md text-body-md text-on-surface-variant">2,010 kcal total</p>
</div>
</div>
<span class="material-symbols-outlined chevron transition-transform text-on-surface-variant">expand_more</span>
</button>
<div class="expandable-content">
<div class="p-4 space-y-3">
<p class="text-center font-body-md text-on-surface-variant py-4 italic">Loading historical meal data...</p>
</div>
</div>
</div>
<!-- Day Item: Oct 22 -->
<div class="day-card group border-b border-outline-variant/20 overflow-hidden transition-all duration-300">
<button class="w-full py-4 flex items-center justify-between px-2 hover:bg-surface-container-high/50 rounded-lg transition-colors" onclick="toggleExpand(this)">
<div class="flex items-center gap-4">
<div class="w-12 h-12 rounded-full bg-surface-container-high flex flex-col items-center justify-center">
<span class="font-label-sm text-label-sm text-on-surface-variant">Oct</span>
<span class="font-title-md text-title-md font-bold text-on-surface">22</span>
</div>
<div class="text-left">
<p class="font-title-md text-title-md font-semibold">Tuesday</p>
<p class="font-body-md text-body-md text-on-surface-variant">1,890 kcal total</p>
</div>
</div>
<span class="material-symbols-outlined chevron transition-transform text-on-surface-variant">expand_more</span>
</button>
<div class="expandable-content">
<div class="p-4 space-y-3">
<p class="text-center font-body-md text-on-surface-variant py-4 italic">Loading historical meal data...</p>
</div>
</div>
</div>
</section>
</main>
<!-- BottomNavBar -->
<nav class="fixed bottom-0 left-0 w-full flex justify-around items-center px-4 py-3 pb-safe bg-surface-container/80 backdrop-blur-md dark:bg-surface-container-highest/80 shadow-lg rounded-t-xl z-50">
<a class="flex flex-col items-center justify-center text-on-surface-variant dark:text-surface-variant p-2 hover:bg-surface-variant dark:hover:bg-inverse-surface transition-transform duration-150 scale-95 active:scale-90" href="#">
<span class="material-symbols-outlined">home</span>
<span class="font-label-lg text-label-lg">Home</span>
</a>
<a class="flex flex-col items-center justify-center bg-primary-container text-on-primary-container dark:bg-primary-fixed-dim dark:text-on-primary-fixed rounded-full px-5 py-1 transition-transform duration-150 scale-95 active:scale-90" href="#">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 1;">history</span>
<span class="font-label-lg text-label-lg">History</span>
</a>
<a class="flex flex-col items-center justify-center text-on-surface-variant dark:text-surface-variant p-2 hover:bg-surface-variant dark:hover:bg-inverse-surface transition-transform duration-150 scale-95 active:scale-90" href="#">
<span class="material-symbols-outlined">settings</span>
<span class="font-label-lg text-label-lg">Settings</span>
</a>
</nav>
<script>
        function toggleExpand(element) {
            const card = element.parentElement;
            const isOpen = card.classList.contains('expanded');
            
            // Close other open cards (optional, for accordion effect)
            /*
            document.querySelectorAll('.day-card').forEach(c => {
                if (c !== card) c.classList.remove('expanded');
            });
            */

            card.classList.toggle('expanded');
        }

        // Simple pulse effect for the active data point
        function animatePoints() {
            const circles = document.querySelectorAll('circle');
            circles.forEach((circle, i) => {
                setTimeout(() => {
                    circle.classList.add('transition-all', 'duration-500', 'scale-125');
                    setTimeout(() => circle.classList.remove('scale-125'), 500);
                }, i * 200);
            });
        }
        
        // Trigger animation on load
        window.addEventListener('DOMContentLoaded', animatePoints);
    </script>
</body></html>

<!-- 历史记录页 - 详情展开 -->
<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>Settings - AI Smart Recipe</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<script id="tailwind-config">
      tailwind.config = {
        darkMode: "class",
        theme: {
          extend: {
            "colors": {
                    "surface-container": "#eeeeed",
                    "surface-container-low": "#f4f3f2",
                    "inverse-surface": "#2f3130",
                    "outline-variant": "#e0c0b2",
                    "surface-variant": "#e3e2e1",
                    "inverse-on-surface": "#f1f0f0",
                    "secondary": "#006e1c",
                    "error": "#ba1a1a",
                    "tertiary-fixed": "#ffddb4",
                    "error-container": "#ffdad6",
                    "on-primary": "#ffffff",
                    "primary": "#a14000",
                    "inverse-primary": "#ffb694",
                    "surface-container-high": "#e9e8e7",
                    "on-secondary-fixed-variant": "#005313",
                    "on-primary-fixed": "#351000",
                    "tertiary-fixed-dim": "#ffb954",
                    "primary-fixed-dim": "#ffb694",
                    "surface-container-lowest": "#ffffff",
                    "on-secondary-container": "#00731e",
                    "secondary-fixed": "#94f990",
                    "surface-dim": "#dadad9",
                    "primary-container": "#f26d21",
                    "surface-container-highest": "#e3e2e1",
                    "primary-fixed": "#ffdbcc",
                    "on-secondary": "#ffffff",
                    "on-primary-container": "#521d00",
                    "surface": "#faf9f8",
                    "on-surface-variant": "#584238",
                    "on-tertiary": "#ffffff",
                    "on-error": "#ffffff",
                    "secondary-fixed-dim": "#78dc77",
                    "on-tertiary-fixed": "#291800",
                    "secondary-container": "#91f78e",
                    "surface-tint": "#a14000",
                    "tertiary-container": "#c8881f",
                    "on-primary-fixed-variant": "#7b2f00",
                    "background": "#faf9f8",
                    "outline": "#8c7166",
                    "on-error-container": "#93000a",
                    "on-tertiary-fixed-variant": "#633f00",
                    "on-secondary-fixed": "#002204",
                    "on-tertiary-container": "#422800",
                    "surface-bright": "#faf9f8",
                    "on-surface": "#1a1c1c",
                    "tertiary": "#835500",
                    "on-background": "#1a1c1c"
            },
            "borderRadius": {
                    "DEFAULT": "1rem",
                    "lg": "2rem",
                    "xl": "3rem",
                    "full": "9999px"
            },
            "spacing": {
                    "xl": "32px",
                    "lg": "24px",
                    "margin-desktop": "32px",
                    "baseline": "4px",
                    "gutter": "16px",
                    "md": "16px",
                    "xs": "4px",
                    "margin-tablet": "24px",
                    "margin-mobile": "16px",
                    "sm": "8px"
            },
            "fontFamily": {
                    "headline-lg": ["Inter"],
                    "display-lg": ["Inter"],
                    "label-sm": ["Inter"],
                    "body-md": ["Inter"],
                    "title-md": ["Inter"],
                    "headline-md": ["Inter"],
                    "label-lg": ["Inter"],
                    "headline-lg-mobile": ["Inter"],
                    "title-lg": ["Inter"],
                    "body-lg": ["Inter"]
            },
            "fontSize": {
                    "headline-lg": ["32px", {"lineHeight": "40px", "fontWeight": "600"}],
                    "display-lg": ["57px", {"lineHeight": "64px", "letterSpacing": "-0.25px", "fontWeight": "700"}],
                    "label-sm": ["11px", {"lineHeight": "16px", "letterSpacing": "0.5px", "fontWeight": "500"}],
                    "body-md": ["14px", {"lineHeight": "20px", "letterSpacing": "0.25px", "fontWeight": "400"}],
                    "title-md": ["16px", {"lineHeight": "24px", "letterSpacing": "0.15px", "fontWeight": "500"}],
                    "headline-md": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                    "label-lg": ["14px", {"lineHeight": "20px", "letterSpacing": "0.1px", "fontWeight": "500"}],
                    "headline-lg-mobile": ["28px", {"lineHeight": "36px", "fontWeight": "600"}],
                    "title-lg": ["22px", {"lineHeight": "28px", "fontWeight": "500"}],
                    "body-lg": ["16px", {"lineHeight": "24px", "letterSpacing": "0.5px", "fontWeight": "400"}]
            }
          },
        },
      }
    </script>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        body { font-family: 'Inter', sans-serif; }
        .no-scrollbar::-webkit-scrollbar { display: none; }
        .no-scrollbar { -ms-overflow-style: none; scrollbar-width: none; }
    </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
</head>
<body class="bg-surface text-on-surface min-h-screen">
<!-- TopAppBar -->
<header class="bg-surface dark:bg-on-surface flex justify-between items-center w-full px-margin-mobile h-16 fixed top-0 z-50">
<div class="flex items-center gap-4">
<div class="w-10 h-10 rounded-full overflow-hidden bg-surface-container">
<img alt="User Profile" class="w-full h-full object-cover" data-alt="A professional, high-quality studio portrait of a friendly individual with soft, warm lighting. The style is clean and modern, following a light-mode aesthetic with a blurred, minimalist background. The color palette is composed of natural skin tones and soft whites, embodying a sense of culinary serenity and wellness." src="https://lh3.googleusercontent.com/aida-public/AB6AXuBdEcq29IjEt-OmvZc3H26fRIimH73KxC0jwoPf9fuG9hIdAXC590h47qQIkmV19NvMlQMf8bcUsADBQRlb7f0rSMWX2hjXdu_b_RsWIR0stdG3q_j-7rzueoUSuTbZr62VWz0BGWYQ3YWnhG9RrDEsQqPbE7e_rYwDYxRmUhI7eVehXSdfRVun9Bn-mpT4c1JA8fRXF3c4Og02jDqmY0E6sDJkuJst2Gs8Co48TZ0NQ4R48vGN7nXXX1OMneUFrba2T-KGu7NmaHxA"/>
</div>
<h1 class="font-headline-md text-headline-md-mobile font-semibold text-primary dark:text-primary-fixed-dim">AI Smart Recipe</h1>
</div>
<button class="text-primary dark:text-primary-fixed-dim hover:bg-surface-variant/50 dark:hover:bg-surface-variant/20 p-2 rounded-full transition-colors duration-200">
<span class="material-symbols-outlined" data-icon="calendar_today">calendar_today</span>
</button>
</header>
<main class="pt-20 pb-32 px-margin-mobile max-w-2xl mx-auto space-y-xl">
<!-- Profile Section -->
<section class="space-y-md"><div class="flex justify-between items-center px-sm mb-4">
<h2 class="font-title-lg text-title-lg text-on-surface">Profile</h2>
<div class="relative">
<img alt="Edit Avatar" class="w-12 h-12 rounded-full object-cover border-2 border-primary-fixed" src="https://lh3.googleusercontent.com/aida-public/AB6AXuCBYcHZafhHJDcHkje4jv4wVDsy4o-HGdF8Ld_uX3EmnC5wVWQ84Y0e5W3G5pMwIza5sCHpCPfIoYiMOGE64zB0S83LfLso3apus8EdQX2hYl2UZHDbu774oR_9UdDVqn0U-LcfT3aaauNOL5A08IsUgu8mV_Hi_iV4wlBXh-op4PkFLuaxvtkzGe91LT-LqBtNk-rnTG7ftN-knRdLY9pOUxzikfcAQPR6oF5X0eyMg3FrUpTcepuxkEwcNyDSfxW_shzhvGopnFMv"/>
<button class="absolute -bottom-1 -right-1 bg-primary text-on-primary p-1 rounded-full shadow-sm scale-75">
<span class="material-symbols-outlined text-[14px]">edit</span>
</button>
</div>
</div>
<div class="space-y-lg">
<!-- Basic Info -->
<div class="space-y-sm">
<h3 class="font-label-lg text-outline px-sm uppercase tracking-wider">Basic Info</h3>
<div class="grid grid-cols-2 gap-3">
<button class="flex items-center justify-between p-md bg-surface-container-low border border-surface-variant/30 rounded-lg shadow-sm hover:border-primary/50 transition-colors text-left">
<div>
<p class="text-label-sm text-outline">Gender</p>
<p class="text-body-lg font-medium">Male</p>
</div>
<span class="material-symbols-outlined text-outline text-[18px]">edit</span>
</button>
<button class="flex items-center justify-between p-md bg-surface-container-low border border-surface-variant/30 rounded-lg shadow-sm hover:border-primary/50 transition-colors text-left">
<div>
<p class="text-label-sm text-outline">Age / BMI</p>
<p class="text-body-lg font-medium">28 / 22.4</p>
</div>
<span class="material-symbols-outlined text-outline text-[18px]">edit</span>
</button>
</div>
</div>
<!-- Goals -->
<div class="space-y-sm">
<h3 class="font-label-lg text-outline px-sm uppercase tracking-wider">Goals</h3>
<div class="bg-surface-container-low border border-surface-variant/30 rounded-lg p-md shadow-sm">
<div class="flex items-center justify-between">
<div class="flex flex-wrap gap-2">
<span class="px-3 py-1 bg-primary/10 text-primary rounded-full text-body-md font-medium">Weight loss</span>
<span class="px-3 py-1 bg-primary/10 text-primary rounded-full text-body-md font-medium">Meal Planning</span>
</div>
<button class="p-1 text-outline hover:text-primary">
<span class="material-symbols-outlined text-[20px]">edit</span>
</button>
</div>
</div>
</div>
<!-- Preferences/Restrictions -->
<div class="space-y-sm">
<h3 class="font-label-lg text-outline px-sm uppercase tracking-wider">Preferences &amp; Restrictions</h3>
<div class="bg-surface-container-low border border-surface-variant/30 rounded-lg p-md shadow-sm">
<div class="flex items-center justify-between">
<div class="flex flex-wrap gap-2">
<span class="px-3 py-1 bg-secondary-container/30 text-secondary rounded-full text-body-md font-medium">Vegan</span>
<span class="px-3 py-1 bg-secondary-container/30 text-secondary rounded-full text-body-md font-medium">No Spicy</span>
<span class="px-3 py-1 bg-secondary-container/30 text-secondary rounded-full text-body-md font-medium">Low Carb</span>
</div>
<button class="p-1 text-outline hover:text-primary">
<span class="material-symbols-outlined text-[20px]">edit</span>
</button>
</div>
</div>
</div>
</div></section>
<!-- AI Configuration Section -->
<section class="space-y-md">
<div class="flex items-center gap-sm px-sm">
<span class="material-symbols-outlined text-primary" data-icon="smart_toy">smart_toy</span>
<h2 class="font-title-lg text-title-lg text-on-surface">AI Configuration</h2>
</div>
<div class="bg-surface-container-low rounded-lg p-lg space-y-lg shadow-sm border border-surface-variant/30">
<div class="space-y-xs">
<label class="font-label-sm text-label-sm text-outline px-1">API Base URL</label>
<input class="w-full bg-surface-container-lowest border-none rounded-md px-md py-sm font-body-lg text-body-lg focus:ring-2 focus:ring-primary-container" placeholder="https://api.openai.com/v1" type="url"/>
</div>
<div class="space-y-xs">
<label class="font-label-sm text-label-sm text-outline px-1">API Key</label>
<div class="relative">
<input class="w-full bg-surface-container-lowest border-none rounded-md px-md py-sm font-body-lg text-body-lg focus:ring-2 focus:ring-primary-container" type="password" value="sk-••••••••••••••••••••"/>
<button class="absolute right-3 top-1/2 -translate-y-1/2 text-outline">
<span class="material-symbols-outlined" data-icon="visibility">visibility</span>
</button>
</div>
</div>
<div class="space-y-xs">
<label class="font-label-sm text-label-sm text-outline px-1">Model Name</label>
<select class="w-full bg-surface-container-lowest border-none rounded-md px-md py-sm font-body-lg text-body-lg focus:ring-2 focus:ring-primary-container appearance-none">
<option>gpt-4-turbo-preview</option>
<option>gpt-3.5-turbo</option>
<option>claude-3-opus</option>
</select>
</div>
</div>
</section>
<!-- App Settings Section -->
<section class="space-y-md">
<h2 class="font-title-lg text-title-lg text-on-surface px-sm">App Settings</h2>
<div class="bg-surface-container-low rounded-lg shadow-sm border border-surface-variant/30 overflow-hidden">
<!-- Theme Toggle -->
<div class="flex items-center justify-between p-lg hover:bg-surface-variant/20 transition-colors">
<div class="flex items-center gap-md">
<span class="material-symbols-outlined text-outline" data-icon="dark_mode">dark_mode</span>
<div>
<p class="font-body-lg text-body-lg">Theme</p>
<p class="font-label-sm text-label-sm text-outline">Switch between light and dark mode</p>
</div>
</div>
<button class="w-12 h-6 bg-surface-container-highest rounded-full relative transition-colors duration-300" id="theme-toggle">
<div class="absolute left-1 top-1 w-4 h-4 bg-primary rounded-full transform transition-transform duration-300"></div>
</button>
</div>
<!-- Divider -->
<div class="h-px bg-surface-variant/30 mx-lg"></div>
<!-- Notifications -->
<div class="flex items-center justify-between p-lg hover:bg-surface-variant/20 transition-colors">
<div class="flex items-center gap-md">
<span class="material-symbols-outlined text-outline" data-icon="notifications">notifications</span>
<div>
<p class="font-body-lg text-body-lg">Notifications</p>
<p class="font-label-sm text-label-sm text-outline">Meal reminders and AI tips</p>
</div>
</div>
<button class="w-12 h-6 bg-primary-container rounded-full relative transition-colors duration-300">
<div class="absolute right-1 top-1 w-4 h-4 bg-on-primary rounded-full transform transition-transform duration-300"></div>
</button>
</div>
</div>
</section>
<!-- About Section -->
<section class="space-y-md">
<h2 class="font-title-lg text-title-lg text-on-surface px-sm">About</h2>
<div class="bg-surface-container-low rounded-lg p-lg shadow-sm border border-surface-variant/30 space-y-md">
<div class="flex justify-between items-center">
<p class="font-body-lg text-body-lg">Version</p>
<p class="font-body-md text-body-md text-outline">2.4.0-stable</p>
</div>
<button class="w-full flex justify-between items-center group">
<p class="font-body-lg text-body-lg">Terms of Service</p>
<span class="material-symbols-outlined text-outline group-hover:text-primary transition-colors" data-icon="chevron_right">chevron_right</span>
</button>
<button class="w-full flex justify-between items-center group">
<p class="font-body-lg text-body-lg">Privacy Policy</p>
<span class="material-symbols-outlined text-outline group-hover:text-primary transition-colors" data-icon="chevron_right">chevron_right</span>
</button>
</div>
</section>
</main>
<!-- BottomNavBar -->
<nav class="fixed bottom-0 left-0 w-full flex justify-around items-center px-4 py-3 pb-safe bg-surface-container/80 backdrop-blur-md dark:bg-surface-container-highest/80 shadow-lg z-50 rounded-t-xl">
<button class="flex flex-col items-center justify-center text-on-surface-variant dark:text-surface-variant p-2 hover:bg-surface-variant dark:hover:bg-inverse-surface scale-95 active:scale-90 transition-transform duration-150">
<span class="material-symbols-outlined" data-icon="home">home</span>
<span class="font-label-lg text-label-lg">Home</span>
</button>
<button class="flex flex-col items-center justify-center text-on-surface-variant dark:text-surface-variant p-2 hover:bg-surface-variant dark:hover:bg-inverse-surface scale-95 active:scale-90 transition-transform duration-150">
<span class="material-symbols-outlined" data-icon="history">history</span>
<span class="font-label-lg text-label-lg">History</span>
</button>
<button class="flex flex-col items-center justify-center bg-primary-container text-on-primary-container dark:bg-primary-fixed-dim dark:text-on-primary-fixed rounded-full px-5 py-1 scale-95 active:scale-90 transition-transform duration-150">
<span class="material-symbols-outlined" data-icon="settings" style="font-variation-settings: 'FILL' 1;">settings</span>
<span class="font-label-lg text-label-lg">Settings</span>
</button>
</nav>
<script>
        // Light/Dark mode toggle logic
        const themeToggle = document.getElementById('theme-toggle');
        const html = document.documentElement;
        let isDarkMode = false;

        themeToggle.addEventListener('click', () => {
            isDarkMode = !isDarkMode;
            if (isDarkMode) {
                html.classList.add('dark');
                themeToggle.classList.remove('bg-surface-container-highest');
                themeToggle.classList.add('bg-primary-container');
                themeToggle.querySelector('div').classList.add('translate-x-6');
            } else {
                html.classList.remove('dark');
                themeToggle.classList.add('bg-surface-container-highest');
                themeToggle.classList.remove('bg-primary-container');
                themeToggle.querySelector('div').classList.remove('translate-x-6');
            }
        });

        // Simple scale interaction for inputs
        document.querySelectorAll('input, textarea, select').forEach(el => {
            el.addEventListener('focus', () => {
                el.parentElement.classList.add('scale-[1.01]');
                el.parentElement.style.transition = 'transform 0.2s ease';
            });
            el.addEventListener('blur', () => {
                el.parentElement.classList.remove('scale-[1.01]');
            });
        });
    </script>
</body></html>