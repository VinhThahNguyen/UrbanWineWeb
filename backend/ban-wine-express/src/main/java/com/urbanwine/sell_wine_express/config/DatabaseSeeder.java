package com.urbanwine.sell_wine_express.config;

import com.urbanwine.sell_wine_express.entity.Category;
import com.urbanwine.sell_wine_express.entity.Wine;
import com.urbanwine.sell_wine_express.repository.CategoryRepository;
import com.urbanwine.sell_wine_express.repository.WineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DatabaseSeeder: Seeds rich mock data in English for wine categories and wine items.
 * Facilitates testing catalog browsing, category filtering, stock availability (E2),
 * and active status business rule (BR-05).
 */
@Component
@Order(2)
@RequiredArgsConstructor
@Slf4j
public class DatabaseSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final WineRepository wineRepository;

    @Override
    public void run(String... args) throws Exception {
        seedCategoriesAndWines();
    }

    private static final BigDecimal VND_MIN_THRESHOLD = new BigDecimal("10000");

    // Bảng giá bán lẻ thực tế tại thị trường Việt Nam (VNĐ)
    private static final Map<String, BigDecimal> REALISTIC_VND_PRICES = Map.ofEntries(
            Map.entry("Château Margaux Premier Grand Cru Classé", new BigDecimal("18500000.00")),
            Map.entry("Penfolds Grange Shiraz", new BigDecimal("16500000.00")),
            Map.entry("Caymus Vineyards Cabernet Sauvignon", new BigDecimal("2850000.00")),
            Map.entry("Tignanello Toscana IGT", new BigDecimal("4200000.00")),
            Map.entry("Catena Zapata Adrianna Vineyard Malbec", new BigDecimal("3400000.00")),
            Map.entry("Domaine de la Romanée-Conti La Tâche", new BigDecimal("125000000.00")),
            Map.entry("Cloudy Bay Sauvignon Blanc", new BigDecimal("980000.00")),
            Map.entry("Louis Jadot Chablis Premier Cru", new BigDecimal("1450000.00")),
            Map.entry("Dr. Loosen Wehlener Sonnenuhr Riesling Kabinett", new BigDecimal("850000.00")),
            Map.entry("Santa Margherita Pinot Grigio", new BigDecimal("690000.00")),
            Map.entry("Dom Pérignon Vintage Brut", new BigDecimal("6200000.00")),
            Map.entry("Veuve Clicquot Yellow Label Brut", new BigDecimal("1850000.00")),
            Map.entry("La Marca Prosecco Superiore DOCG", new BigDecimal("590000.00")),
            Map.entry("Château d'Esclans Whispering Angel Rosé", new BigDecimal("890000.00")),
            Map.entry("Miraval Côtes de Provence Rosé", new BigDecimal("850000.00")),
            Map.entry("Château d'Yquem Premier Cru Supérieur", new BigDecimal("12500000.00")),
            Map.entry("Taylor Fladgate 20 Year Old Tawny Port", new BigDecimal("1950000.00")),
            Map.entry("Discontinued Vintage Reserve (Hidden)", new BigDecimal("1150000.00"))
    );

    private void seedCategoriesAndWines() {
        List<Wine> existingWines = wineRepository.findAll();
        if (!existingWines.isEmpty()) {
            List<Wine> toUpdate = new ArrayList<>();
            boolean hasLowStock = existingWines.stream().anyMatch(w -> w.getStockQuantity() <= 5);
            for (Wine w : existingWines) {
                boolean changed = false;
                if (hasLowStock && Boolean.TRUE.equals(w.getIsActive())) {
                    w.setStockQuantity(40);
                    changed = true;
                }
                if (w.getPrice() == null || w.getPrice().compareTo(VND_MIN_THRESHOLD) < 0) {
                    BigDecimal vndPrice = REALISTIC_VND_PRICES.getOrDefault(
                            w.getWineName(),
                            convertLegacyPriceToVnd(w.getPrice())
                    );
                    w.setPrice(vndPrice);
                    changed = true;
                }
                if (changed) {
                    toUpdate.add(w);
                }
            }
            if (!toUpdate.isEmpty()) {
                wineRepository.saveAll(toUpdate);
                log.info("========== [DATABASE SEED] ĐÃ CẬP NHẬT GIÁ VNĐ THỰC TẾ / TỒN KHO CHO {} LOẠI RƯỢU ==========", toUpdate.size());
            }
            return;
        }

        log.info("========== [DATABASE SEED] STARTING ENGLISH SAMPLE DATA SEEDING (40 BOTTLES EACH) ==========");

        // 1. Categories in English
        Category redWine = buildCategory("Red Wine", "Rich, full-bodied and robust red wines fermented from dark-skinned grapes.");
        Category whiteWine = buildCategory("White Wine", "Crisp, elegant, and refreshing white wines with delicate fruity and floral notes.");
        Category sparklingWine = buildCategory("Sparkling Wine", "Celebratory sparkling wines, Champagne, and Prosecco featuring lively effervescence.");
        Category roseWine = buildCategory("Rosé Wine", "Charming pink-tinted wines offering a fresh blend of red berry freshness and crisp acidity.");
        Category dessertWine = buildCategory("Dessert & Fortified Wine", "Luscious sweet and fortified wines such as Port, Sherry, and late-harvest vintages.");

        categoryRepository.saveAll(List.of(redWine, whiteWine, sparklingWine, roseWine, dessertWine));

        // 2. Comprehensive Wine List in English (mỗi loại tầm 40 chai)
        List<Wine> sampleWines = List.of(
                // --- Red Wines ---
                Wine.builder()
                        .wineName("Château Margaux Premier Grand Cru Classé")
                        .wineryName("Château Margaux")
                        .origin("Bordeaux, France")
                        .grapeVariety("Cabernet Sauvignon, Merlot, Petit Verdot")
                        .vintageYear(2018)
                        .description("Extraordinary elegance featuring expressive aromas of ripe blackcurrant, dark violets, subtle cedar, and refined velvety tannins.")
                        .price(REALISTIC_VND_PRICES.get("Château Margaux Premier Grand Cru Classé"))
                        .abv(13.5)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?w=500")
                        .isActive(true)
                        .category(redWine)
                        .build(),

                Wine.builder()
                        .wineName("Penfolds Grange Shiraz")
                        .wineryName("Penfolds")
                        .origin("Barossa Valley, Australia")
                        .grapeVariety("Shiraz, Cabernet Sauvignon")
                        .vintageYear(2019)
                        .description("Iconic Australian powerhouse displaying intense dark plum, savory licorice, espresso roast, and monumental complexity.")
                        .price(REALISTIC_VND_PRICES.get("Penfolds Grange Shiraz"))
                        .abv(14.5)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1558001373-7b93ee48ffa0?w=500")
                        .isActive(true)
                        .category(redWine)
                        .build(),

                Wine.builder()
                        .wineName("Caymus Vineyards Cabernet Sauvignon")
                        .wineryName("Caymus Vineyards")
                        .origin("Napa Valley, California, USA")
                        .grapeVariety("Cabernet Sauvignon")
                        .vintageYear(2021)
                        .description("Opulent and lush with layers of ripe blackberry, cassis, rich vanilla bean, and silky cocoa nuances.")
                        .price(REALISTIC_VND_PRICES.get("Caymus Vineyards Cabernet Sauvignon"))
                        .abv(14.6)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1506377247377-2a5b3b417ebb?w=500")
                        .isActive(true)
                        .category(redWine)
                        .build(),

                Wine.builder()
                        .wineName("Tignanello Toscana IGT")
                        .wineryName("Marchesi Antinori")
                        .origin("Tuscany, Italy")
                        .grapeVariety("Sangiovese, Cabernet Sauvignon, Cabernet Franc")
                        .vintageYear(2020)
                        .description("A benchmark Super Tuscan showing vibrant sour cherry, crushed herbs, tobacco leaf, and mineral precision.")
                        .price(REALISTIC_VND_PRICES.get("Tignanello Toscana IGT"))
                        .abv(14.0)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1569919659476-f0852f6834b7?w=500")
                        .isActive(true)
                        .category(redWine)
                        .build(),

                Wine.builder()
                        .wineName("Catena Zapata Adrianna Vineyard Malbec")
                        .wineryName("Bodega Catena Zapata")
                        .origin("Mendoza, Argentina")
                        .grapeVariety("Malbec")
                        .vintageYear(2019)
                        .description("High-altitude brilliance offering blue floral aromas, ripe black cherries, flinty minerality, and fine-grained structure.")
                        .price(REALISTIC_VND_PRICES.get("Catena Zapata Adrianna Vineyard Malbec"))
                        .abv(14.0)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1584916201218-f4242ceb4809?w=500")
                        .isActive(true)
                        .category(redWine)
                        .build(),

                Wine.builder()
                        .wineName("Domaine de la Romanée-Conti La Tâche")
                        .wineryName("Domaine de la Romanée-Conti")
                        .origin("Burgundy, France")
                        .grapeVariety("Pinot Noir")
                        .vintageYear(2017)
                        .description("Peerless ethereal Pinot Noir revealing wild strawberries, rose petals, truffle, and endless harmonious finish.")
                        .price(REALISTIC_VND_PRICES.get("Domaine de la Romanée-Conti La Tâche"))
                        .abv(13.0)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?w=500")
                        .isActive(true)
                        .category(redWine)
                        .build(),

                // --- White Wines ---
                Wine.builder()
                        .wineName("Cloudy Bay Sauvignon Blanc")
                        .wineryName("Cloudy Bay")
                        .origin("Marlborough, New Zealand")
                        .grapeVariety("Sauvignon Blanc")
                        .vintageYear(2023)
                        .description("A vibrant, expressive white bursting with zesty kaffir lime, passionfruit, crisp lemongrass, and crystalline acidity.")
                        .price(REALISTIC_VND_PRICES.get("Cloudy Bay Sauvignon Blanc"))
                        .abv(13.0)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1584916201218-f4242ceb4809?w=500")
                        .isActive(true)
                        .category(whiteWine)
                        .build(),

                Wine.builder()
                        .wineName("Louis Jadot Chablis Premier Cru")
                        .wineryName("Maison Louis Jadot")
                        .origin("Chablis, Burgundy, France")
                        .grapeVariety("Chardonnay")
                        .vintageYear(2022)
                        .description("Crisp, bone-dry and pure expression of limestone terroir with notes of green apple, wet stone, and lemon zest.")
                        .price(REALISTIC_VND_PRICES.get("Louis Jadot Chablis Premier Cru"))
                        .abv(12.5)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1568213816046-0ee1c42bd559?w=500")
                        .isActive(true)
                        .category(whiteWine)
                        .build(),

                Wine.builder()
                        .wineName("Dr. Loosen Wehlener Sonnenuhr Riesling Kabinett")
                        .wineryName("Weingut Dr. Loosen")
                        .origin("Mosel, Germany")
                        .grapeVariety("Riesling")
                        .vintageYear(2021)
                        .description("Delicately balanced off-dry Riesling bursting with white peach, slate minerality, and vibrant natural acidity.")
                        .price(REALISTIC_VND_PRICES.get("Dr. Loosen Wehlener Sonnenuhr Riesling Kabinett"))
                        .abv(8.5)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1558001373-7b93ee48ffa0?w=500")
                        .isActive(true)
                        .category(whiteWine)
                        .build(),

                Wine.builder()
                        .wineName("Santa Margherita Pinot Grigio")
                        .wineryName("Santa Margherita")
                        .origin("Alto Adige, Italy")
                        .grapeVariety("Pinot Grigio")
                        .vintageYear(2022)
                        .description("Clean and crisp straw-yellow white wine with refreshing golden delicious apple aromas and a clean citrus finish.")
                        .price(REALISTIC_VND_PRICES.get("Santa Margherita Pinot Grigio"))
                        .abv(12.5)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1506377247377-2a5b3b417ebb?w=500")
                        .isActive(true)
                        .category(whiteWine)
                        .build(),

                // --- Sparkling Wines ---
                Wine.builder()
                        .wineName("Dom Pérignon Vintage Brut")
                        .wineryName("Moët & Chandon")
                        .origin("Champagne, France")
                        .grapeVariety("Chardonnay, Pinot Noir")
                        .vintageYear(2013)
                        .description("Remarkable precision and tension with lingering toasted brioche, white flowers, citrus peel, and silken effervescence.")
                        .price(REALISTIC_VND_PRICES.get("Dom Pérignon Vintage Brut"))
                        .abv(12.5)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1560512823-829485b8bf24?w=500")
                        .isActive(true)
                        .category(sparklingWine)
                        .build(),

                Wine.builder()
                        .wineName("Veuve Clicquot Yellow Label Brut")
                        .wineryName("Veuve Clicquot Ponsardin")
                        .origin("Champagne, France")
                        .grapeVariety("Pinot Noir, Chardonnay, Pinot Meunier")
                        .vintageYear(2021)
                        .description("Iconic Champagne offering strength and silkiness with aromas of yellow and white fruits, vanilla, and brioche.")
                        .price(REALISTIC_VND_PRICES.get("Veuve Clicquot Yellow Label Brut"))
                        .abv(12.0)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1560512823-829485b8bf24?w=500")
                        .isActive(true)
                        .category(sparklingWine)
                        .build(),

                Wine.builder()
                        .wineName("La Marca Prosecco Superiore DOCG")
                        .wineryName("La Marca")
                        .origin("Veneto, Italy")
                        .grapeVariety("Glera")
                        .vintageYear(2022)
                        .description("Sparkling Italian delight featuring ripe honeysuckle, golden apple, fresh peach, and a light refreshing sparkle.")
                        .price(REALISTIC_VND_PRICES.get("La Marca Prosecco Superiore DOCG"))
                        .abv(11.0)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?w=500")
                        .isActive(true)
                        .category(sparklingWine)
                        .build(),

                // --- Rosé Wines ---
                Wine.builder()
                        .wineName("Château d'Esclans Whispering Angel Rosé")
                        .wineryName("Château d'Esclans")
                        .origin("Côtes de Provence, France")
                        .grapeVariety("Grenache, Cinsault, Rolle")
                        .vintageYear(2022)
                        .description("World-renowned pale pink rosé featuring delicate red currant, citrus blossom, and a round, crisp dry profile.")
                        .price(REALISTIC_VND_PRICES.get("Château d'Esclans Whispering Angel Rosé"))
                        .abv(13.0)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1558001373-7b93ee48ffa0?w=500")
                        .isActive(true)
                        .category(roseWine)
                        .build(),

                Wine.builder()
                        .wineName("Miraval Côtes de Provence Rosé")
                        .wineryName("Château Miraval")
                        .origin("Provence, France")
                        .grapeVariety("Cinsault, Grenache, Syrah, Rolle")
                        .vintageYear(2022)
                        .description("Elegant pale pink with aromas of fresh red berries, delicate white flowers, and refreshing salinity.")
                        .price(REALISTIC_VND_PRICES.get("Miraval Côtes de Provence Rosé"))
                        .abv(13.0)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1569919659476-f0852f6834b7?w=500")
                        .isActive(true)
                        .category(roseWine)
                        .build(),

                // --- Dessert & Fortified Wines ---
                Wine.builder()
                        .wineName("Château d'Yquem Premier Cru Supérieur")
                        .wineryName("Château d'Yquem")
                        .origin("Sauternes, Bordeaux, France")
                        .grapeVariety("Sémillon, Sauvignon Blanc")
                        .vintageYear(2016)
                        .description("The pinnacle of sweet wines with unmatched layers of apricot confit, candied citrus, acacia honey, and infinite length.")
                        .price(REALISTIC_VND_PRICES.get("Château d'Yquem Premier Cru Supérieur"))
                        .abv(14.0)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1506377247377-2a5b3b417ebb?w=500")
                        .isActive(true)
                        .category(dessertWine)
                        .build(),

                Wine.builder()
                        .wineName("Taylor Fladgate 20 Year Old Tawny Port")
                        .wineryName("Taylor Fladgate")
                        .origin("Douro Valley, Portugal")
                        .grapeVariety("Touriga Nacional, Touriga Francesa")
                        .vintageYear(2003)
                        .description("Matured in seasoned oak casks, showing opulent aromas of dried figs, walnuts, toffee, and warm spice.")
                        .price(REALISTIC_VND_PRICES.get("Taylor Fladgate 20 Year Old Tawny Port"))
                        .abv(20.0)
                        .stockQuantity(40)
                        .imageUrl("https://images.unsplash.com/photo-1584916201218-f4242ceb4809?w=500")
                        .isActive(true)
                        .category(dessertWine)
                        .build(),

                // --- Inactive Test Wine (BR-05 verification) ---
                Wine.builder()
                        .wineName("Discontinued Vintage Reserve (Hidden)")
                        .wineryName("Old Cellar Estate")
                        .origin("Colchagua Valley, Chile")
                        .grapeVariety("Carménère")
                        .vintageYear(2015)
                        .description("Archived product used strictly to verify BR-05 rule (should not appear in public catalog).")
                        .price(REALISTIC_VND_PRICES.get("Discontinued Vintage Reserve (Hidden)"))
                        .abv(13.5)
                        .stockQuantity(10)
                        .imageUrl("https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?w=500")
                        .isActive(false) // BR-05: Inactive product
                        .category(redWine)
                        .build()
        );

        wineRepository.saveAll(sampleWines);
        log.info("========== [DATABASE SEED] SUCCESSFULLY SEEDED {} CATEGORIES AND {} WINES ==========", 5, sampleWines.size());
    }

    private BigDecimal convertLegacyPriceToVnd(BigDecimal legacyPrice) {
        if (legacyPrice == null || legacyPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return new BigDecimal("850000.00");
        }
        // Quy đổi giá cũ (USD-scale) sang VNĐ và làm tròn đến 10.000đ
        BigDecimal rawVnd = legacyPrice.multiply(new BigDecimal("25000"));
        BigDecimal tenThousand = new BigDecimal("10000");
        return rawVnd.divide(tenThousand, 0, RoundingMode.HALF_UP)
                .multiply(tenThousand)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private Category buildCategory(String name, String description) {
        return Category.builder()
                .categoryName(name)
                .description(description)
                .build();
    }
}
