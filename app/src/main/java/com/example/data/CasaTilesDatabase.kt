package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TileItem::class, SanitaryItem::class, DoorItem::class, SavedQuote::class],
    version = 1,
    exportSchema = false
)
abstract class CasaTilesDatabase : RoomDatabase() {
    abstract fun casaTilesDao(): CasaTilesDao

    companion object {
        @Volatile
        private var INSTANCE: CasaTilesDatabase? = null

        fun getInstance(context: Context): CasaTilesDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CasaTilesDatabase::class.java,
                    "casa_tiles_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object CasaSeedData {
    val defaultTiles = listOf(
        TileItem(
            name = "Carrara Bianco Porcelain",
            application = "Floor & Wall",
            finish = "Polished Marble",
            widthInches = 24.0,
            heightInches = 48.0,
            pricePerSqFt = 620,
            tilesPerBox = 2,
            swatchHex = "#E9E6E1",
            textureNote = "Soft silver veining on cool ivory porcelain"
        ),
        TileItem(
            name = "Roman Travertine Matte",
            application = "Floor",
            finish = "Matte Stone",
            widthInches = 24.0,
            heightInches = 24.0,
            pricePerSqFt = 440,
            tilesPerBox = 4,
            swatchHex = "#D8CBB8",
            textureNote = "Warm linear travertine grain with velvet sheen"
        ),
        TileItem(
            name = "Nero Marquina Glazed",
            application = "Floor & Wall",
            finish = "High Gloss",
            widthInches = 24.0,
            heightInches = 48.0,
            pricePerSqFt = 690,
            tilesPerBox = 2,
            swatchHex = "#2A2C30",
            textureNote = "Deep charcoal slab with crisp white lightning veins"
        ),
        TileItem(
            name = "Nordic Oak Wood-Look",
            application = "Floor",
            finish = "Textured Matte",
            widthInches = 8.0,
            heightInches = 48.0,
            pricePerSqFt = 480,
            tilesPerBox = 6,
            swatchHex = "#A7835E",
            textureNote = "Natural oak plank grain with rectified edges"
        ),
        TileItem(
            name = "Warm Pietra Grey",
            application = "Floor",
            finish = "Lappato Satin",
            widthInches = 32.0,
            heightInches = 32.0,
            pricePerSqFt = 560,
            tilesPerBox = 3,
            swatchHex = "#8C8A84",
            textureNote = "Architectural greige limestone effect"
        ),
        TileItem(
            name = "Calacatta Brass Vein",
            application = "Wall",
            finish = "Polished Ceramic",
            widthInches = 12.0,
            heightInches = 24.0,
            pricePerSqFt = 360,
            tilesPerBox = 8,
            swatchHex = "#F0ECE4",
            textureNote = "Warm alabaster wall tile with delicate gold veining"
        ),
        TileItem(
            name = "Desert Zellige Terracotta",
            application = "Wall",
            finish = "Artisan Gloss",
            widthInches = 4.0,
            heightInches = 12.0,
            pricePerSqFt = 520,
            tilesPerBox = 20,
            swatchHex = "#C99D7A",
            textureNote = "Handcrafted undulating glaze for feature backsplashes"
        ),
        TileItem(
            name = "Basalt Slate Anti-Slip",
            application = "Floor",
            finish = "R11 Anti-Slip",
            widthInches = 12.0,
            heightInches = 24.0,
            pricePerSqFt = 390,
            tilesPerBox = 8,
            swatchHex = "#55585C",
            textureNote = "Wet-area safe stone texture ideal for bathrooms"
        )
    )

    val defaultSanitary = listOf(
        SanitaryItem(
            name = "Porta One-Piece Commode",
            category = "Commode",
            model = "PR-820 Soft-Close",
            unitPrice = 42500,
            finishHex = "#F5F5F3"
        ),
        SanitaryItem(
            name = "Grohe Wall-Hung WC Set",
            category = "Commode",
            model = "GH-WC-401 Concealed",
            unitPrice = 78000,
            finishHex = "#F0EFEA"
        ),
        SanitaryItem(
            name = "Oak Floating Vanity 36\"",
            category = "Vanity / Basin",
            model = "CT-VAN-36O Quartz",
            unitPrice = 64000,
            finishHex = "#B38A62"
        ),
        SanitaryItem(
            name = "Marble Vessel Counter Basin",
            category = "Vanity / Basin",
            model = "CT-BSN-19M Round",
            unitPrice = 28500,
            finishHex = "#E5DFD5"
        ),
        SanitaryItem(
            name = "Brushed Brass Rain Shower Set",
            category = "Shower Set",
            model = "CT-SHW-BR2 Thermostatic",
            unitPrice = 36000,
            finishHex = "#B88A44"
        ),
        SanitaryItem(
            name = "Matte Black Concealed Shower",
            category = "Shower Set",
            model = "CT-SHW-MB5 Overhead",
            unitPrice = 44500,
            finishHex = "#24262A"
        ),
        SanitaryItem(
            name = "Solid Brass Basin Mixer",
            category = "Faucet",
            model = "CT-FCT-B12 Tall",
            unitPrice = 16800,
            finishHex = "#C29754"
        ),
        SanitaryItem(
            name = "Brushed Nickel Pull-Out Tap",
            category = "Faucet",
            model = "CT-FCT-K09 Kitchen",
            unitPrice = 21500,
            finishHex = "#9EA3A8"
        )
    )

    val defaultDoors = listOf(
        DoorItem(
            name = "Burma Teak Solid Flush Door",
            material = "Wooden",
            sizeLabel = "3.5 × 7 ft",
            unitPrice = 58000,
            finishHex = "#7A5233"
        ),
        DoorItem(
            name = "American Walnut Veneer Door",
            material = "Wooden",
            sizeLabel = "3 × 7 ft",
            unitPrice = 42000,
            finishHex = "#4E3626"
        ),
        DoorItem(
            name = "Moisture-Shield WPC Bath Door",
            material = "PVC/WPC",
            sizeLabel = "2.5 × 7 ft",
            unitPrice = 22500,
            finishHex = "#C7B59B"
        ),
        DoorItem(
            name = "Frosted PVC Washroom Door",
            material = "PVC/WPC",
            sizeLabel = "2.5 × 7 ft",
            unitPrice = 15800,
            finishHex = "#D8D6D0"
        ),
        DoorItem(
            name = "Slim Black Aluminum Glass Door",
            material = "Glass",
            sizeLabel = "3 × 7.5 ft",
            unitPrice = 68500,
            finishHex = "#2E3338"
        ),
        DoorItem(
            name = "Tempered Shower Partition Door",
            material = "Glass",
            sizeLabel = "2.5 × 6.5 ft",
            unitPrice = 48000,
            finishHex = "#9FB3BD"
        )
    )
}
