package com.example.data.model

data class Property(
    val id: String,
    val title: String,
    val type: PropertyType,
    val price: String, // e.g. "₹55 Lakhs"
    val numericPrice: Double, // in Lakhs, e.g. 55.0 or 120.0
    val area: String, // e.g. "1200 Sq Ft" or "200 Sq Yards"
    val location: String, // e.g. "Kukatpally, Hyderabad"
    val city: String, // e.g. "Hyderabad", "Warangal", etc.
    val landmarks: List<String>,
    val reraApproved: Boolean,
    val approvalType: String, // "HMDA Approved", "DTCP Approved", "GP Layout", etc.
    val description: String,
    val imagePlaceholder: String, // A string describing a background vector/color of the card
    val stampDutyEstimate: String // Estimated stamp duty & registration
)

enum class PropertyType {
    FLAT, VILLA, PLOT, FARMLAND, COMMERCIAL, RENTAL
}

object SamplePropertyData {
    val listings = listOf(
        Property(
            id = "prop_1",
            title = "Modern 2BHK Residential Flat",
            type = PropertyType.FLAT,
            price = "₹58 Lakhs",
            numericPrice = 58.0,
            area = "1250 Sq Ft",
            location = "Miyapur, Hyderabad",
            city = "Hyderabad",
            landmarks = listOf("Miyapur Metro Station (1.5 km)", "Sentia School", "Srikara Hospital"),
            reraApproved = true,
            approvalType = "HMDA Approved",
            description = "Spacious 2BHK flat with excellent ventilation, east-facing entry, 24/7 water supply, power backup, and dedicated car parking. Close proximity to Miyapur metro station makes commuting to HITEC City a breeze.",
            imagePlaceholder = "modern_flat",
            stampDutyEstimate = "₹4.35 Lakhs (7.5%)"
        ),
        Property(
            id = "prop_2",
            title = "Luxury 4BHK Gated Villa",
            type = PropertyType.VILLA,
            price = "₹3.2 Crores",
            numericPrice = 320.0,
            area = "3600 Sq Ft",
            location = "Kokapet, Hyderabad",
            city = "Hyderabad",
            landmarks = listOf("Outer Ring Road Exit 1", "Rockwell International School", "Continental Hospital"),
            reraApproved = true,
            approvalType = "HMDA Approved",
            description = "Stunning 4BHK premium villa in a high-end gated community. Comes with a private garden, private home theater room, home automation, and 100% power backup. Strategically located near financial district.",
            imagePlaceholder = "luxury_villa",
            stampDutyEstimate = "₹24.0 Lakhs (7.5%)"
        ),
        Property(
            id = "prop_3",
            title = "DTCP Approved 200 Sq Yd Plot",
            type = PropertyType.PLOT,
            price = "₹24 Lakhs",
            numericPrice = 24.0,
            area = "200 Sq Yards",
            location = "Hanamkonda, Warangal",
            city = "Warangal",
            landmarks = listOf("NIT Warangal (3 km)", "Hunter Road", "Kakatiya University"),
            reraApproved = false,
            approvalType = "DTCP Approved",
            description = "Prime residential plot in a fast-developing neighborhood with clear title. Layout has black-top roads, electricity supply, underground drainage, and water connection. Great investment potential.",
            imagePlaceholder = "open_plot",
            stampDutyEstimate = "₹1.8 Lakhs (7.5%)"
        ),
        Property(
            id = "prop_4",
            title = "Fenced 1 Acre Farm Land",
            type = PropertyType.FARMLAND,
            price = "₹45 Lakhs",
            numericPrice = 45.0,
            area = "1 Acre",
            location = "Shamshabad Outer, Hyderabad",
            city = "Hyderabad",
            landmarks = listOf("RGIA Airport (12 km)", "Srisailam Highway", "Hardware Park"),
            reraApproved = false,
            approvalType = "GP Layout",
            description = "Beautiful red-soil farm land suitable for organic cultivation or farmhouses. Fully fenced, fitted with continuous drip irrigation, and containing pre-planted mango and teak trees. Clear titles and immediate registration.",
            imagePlaceholder = "farm_land",
            stampDutyEstimate = "₹3.37 Lakhs (7.5%)"
        ),
        Property(
            id = "prop_5",
            title = "3BHK Semi-Furnished Flat",
            type = PropertyType.FLAT,
            price = "₹85 Lakhs",
            numericPrice = 85.0,
            area = "1750 Sq Ft",
            location = "Khammam Bypass, Khammam",
            city = "Khammam",
            landmarks = listOf("New Bus Stand Complex", "Mamata Medical College", "Ngo's Colony"),
            reraApproved = true,
            approvalType = "DTCP Approved",
            description = "Excellent 3BHK flat on a mid-level floor. Modern modular kitchen, complete wardrobe work in all bedrooms, and wide continuous balconies. Easy connectivity to highway, schools, and hospitals.",
            imagePlaceholder = "semi_flat",
            stampDutyEstimate = "₹6.37 Lakhs (7.5%)"
        ),
        Property(
            id = "prop_6",
            title = "Commercial Shop / Space",
            type = PropertyType.COMMERCIAL,
            price = "₹1.1 Crores",
            numericPrice = 110.0,
            area = "800 Sq Ft",
            location = "Karimnagar Main Road",
            city = "Karimnagar",
            landmarks = listOf("Court Road Junction", "Government Hospital", "Bus Stand City Center"),
            reraApproved = true,
            approvalType = "Municipal Approval",
            description = "High-footfall ground floor commercial shop setup. Suitable for retail showrooms, medical clinics, or banks. Strategic signage space, dedicated customer parking, and robust fire security measures in place.",
            imagePlaceholder = "commercial_shop",
            stampDutyEstimate = "₹8.25 Lakhs (7.5%)"
        ),
        Property(
            id = "prop_7",
            title = "Premium 3BHK Rental Penthouse",
            type = PropertyType.RENTAL,
            price = "₹35,000 / month",
            numericPrice = 0.35, // rent is in fraction of lakhs
            area = "2200 Sq Ft",
            location = "Gachibowli, Hyderabad",
            city = "Hyderabad",
            landmarks = listOf("DLF Cyber City (1 km)", "Gachibowli Stadium", "IIIT Hyderabad"),
            reraApproved = false,
            approvalType = "Owner Leased",
            description = "Spacious penthouse with a gigantic private terrace offering a complete panoramic view of Gachibowli. Fully modular premium kitchen, high-quality false ceiling, and active clubhouse facilities.",
            imagePlaceholder = "rental_home",
            stampDutyEstimate = "N/A - Rental"
        )
    )
}
