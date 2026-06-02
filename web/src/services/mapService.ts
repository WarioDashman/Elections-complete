import type { FeatureCollection } from "geojson"

const BASE_URL = import.meta.env.VITE_API_URL

export async function getConstituencyMap(electionId: string): Promise<FeatureCollection> {
    const response = await fetch(
        `${BASE_URL}/map/constituencies?electionId=${electionId}`
    )

    if (!response.ok) {
        throw new Error(`Kon map data niet ophalen (${response.status})`)
    }

    const data = await response.json()

    if (!data || data.type !== "FeatureCollection") {
        throw new Error("Ongeldige GeoJSON response")
    }

    return data
}
