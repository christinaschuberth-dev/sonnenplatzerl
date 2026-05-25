export const categoryMap = {
    'restaurant': 'Restaurant',
    'cafe': 'Café',
    'bar': 'Bar',
    'pub': 'Pub',
    'public_building': 'Gebäude'
}

export function getCategoryName(category) {
    return categoryMap[category] ?? category;
}