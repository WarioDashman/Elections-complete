import data from "./constituencyData.ts";

const municipalityToConstituency = data.municipalities;

export const constituencyToMunicipalities: Record<number, string[]> =
    Object.entries(municipalityToConstituency).reduce(
        (acc, [municipality, constituencyId]) => {
            if (!acc[constituencyId]) {
                acc[constituencyId] = [];
            }

            acc[constituencyId].push(municipality);

            return acc;
        },
        {} as Record<number, string[]>
    );
