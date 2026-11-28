<?php
require_once __DIR__ . '/config.php';

$search = trim($_POST['search'] ?? '');
$city = trim($_POST['city'] ?? '');
$category = trim($_POST['category'] ?? '');
$onlyHalal = (int)($_POST['only_halal'] ?? 0);
$onlyAvailable = (int)($_POST['only_available'] ?? 0);
$onlyByoc = (int)($_POST['only_byoc'] ?? 0);
$sort = trim($_POST['sort'] ?? 'default');

if ($city === 'Semua Wilayah') {
    $city = '';
}
if ($category === 'Semua Kategori') {
    $category = '';
}
$like = '%' . $search . '%';

$sql = "SELECT * FROM merchants
        WHERE (? = '' OR name LIKE ? OR district LIKE ? OR story LIKE ? OR id IN (SELECT merchant_id FROM rescue_bags WHERE bag_name LIKE ?))
        AND (? = '' OR city = ?)
        AND (? = '' OR category = ?)
        AND (? = 0 OR is_halal = 1)
        AND (? = 0 OR allows_byoc = 1)";

$minPrice = "(SELECT MIN(rb.rescue_price_idr) FROM rescue_bags rb WHERE rb.merchant_id = merchants.id)";
$maxDisc = "(SELECT MAX(ROUND((rb.original_value_idr - rb.rescue_price_idr) * 100 / rb.original_value_idr)) FROM rescue_bags rb WHERE rb.merchant_id = merchants.id AND rb.original_value_idr > 0)";

if ($sort === 'cheapest') {
    $sql .= " ORDER BY $minPrice IS NULL, $minPrice ASC, id ASC";
} else if ($sort === 'discount') {
    $sql .= " ORDER BY $maxDisc DESC, id ASC";
} else if ($sort === 'rating') {
    $sql .= " ORDER BY rating DESC, id ASC";
} else {
    $sql .= " ORDER BY id ASC";
}

$stmt = $conn->prepare($sql);
$stmt->bind_param("sssssssssii", $search, $like, $like, $like, $like, $city, $city, $category, $category, $onlyHalal, $onlyByoc);
$stmt->execute();
$res = $stmt->get_result();

$bagStmt = $conn->prepare("SELECT * FROM rescue_bags WHERE merchant_id = ? ORDER BY quota_available DESC, rescue_price_idr ASC");

$merchants = [];
while ($row = $res->fetch_assoc()) {
    $mId = (int)$row['id'];
    $bagStmt->bind_param("i", $mId);
    $bagStmt->execute();
    $bagRes = $bagStmt->get_result();

    $bags = [];
    $totalQuota = 0;
    $lowestPrice = 0;
    $maxDiscount = 0;

    while ($b = $bagRes->fetch_assoc()) {
        $orig = (int)$b['original_value_idr'];
        $price = (int)$b['rescue_price_idr'];
        $quota = (int)$b['quota_available'];
        $disc = ($orig > 0) ? (int)((($orig - $price) * 200 + $orig) / ($orig * 2)) : 0;

        $totalQuota += $quota;
        if ($lowestPrice === 0 || $price < $lowestPrice) {
            $lowestPrice = $price;
        }
        if ($disc > $maxDiscount) {
            $maxDiscount = $disc;
        }

        $bags[] = [
            'id' => (int)$b['id'],
            'merchant_id' => (int)$b['merchant_id'],
            'bag_name' => $b['bag_name'],
            'description' => $b['description'],
            'original_value_idr' => $orig,
            'rescue_price_idr' => $price,
            'weight_kg' => (float)$b['weight_kg'],
            'quota_available' => $quota,
            'production_time' => $b['production_time'],
            'consume_before' => $b['consume_before'],
            'pickup_window' => $b['pickup_window'],
            'allergens' => $b['allergens'],
            'hygiene_verified' => (int)$b['hygiene_verified'],
            'bag_image_url' => $b['bag_image_url']
        ];
    }

    if ($onlyAvailable === 1 && $totalQuota <= 0) {
        continue;
    }

    $merchants[] = [
        'id' => $mId,
        'name' => $row['name'],
        'category' => $row['category'],
        'city' => $row['city'],
        'district' => $row['district'],
        'address' => $row['address'],
        'latitude' => (float)$row['latitude'],
        'longitude' => (float)$row['longitude'],
        'phone_store' => $row['phone_store'],
        'image_url' => $row['image_url'],
        'is_halal' => (int)$row['is_halal'],
        'allows_byoc' => (int)$row['allows_byoc'],
        'byoc_discount_idr' => (int)$row['byoc_discount_idr'],
        'closing_time' => $row['closing_time'],
        'rating' => (float)$row['rating'],
        'story' => $row['story'],
        'total_quota' => $totalQuota,
        'lowest_price_idr' => $lowestPrice,
        'max_discount_percent' => $maxDiscount,
        'rescue_bags' => $bags
    ];
}

sendResponse('SUCCESS', 'Data mitra berhasil diambil', $merchants);
