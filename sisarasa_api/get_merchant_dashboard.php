<?php
require_once __DIR__ . '/config.php';

$merchantId = (int)($_GET['merchant_id'] ?? 0);
if ($merchantId <= 0) {
    sendResponse('ERROR', 'merchant_id wajib diisi');
}

$mStmt = $conn->prepare("SELECT * FROM merchants WHERE id = ? LIMIT 1");
$mStmt->bind_param("i", $merchantId);
$mStmt->execute();
$mRes = $mStmt->get_result();
if ($mRes->num_rows === 0) {
    sendResponse('ERROR', 'Mitra toko tidak ditemukan');
}
$merchant = $mRes->fetch_assoc();
$merchant['id'] = (int)$merchant['id'];
$merchant['latitude'] = (float)$merchant['latitude'];
$merchant['longitude'] = (float)$merchant['longitude'];
$merchant['is_halal'] = (int)$merchant['is_halal'];
$merchant['allows_byoc'] = (int)$merchant['allows_byoc'];
$merchant['byoc_discount_idr'] = (int)$merchant['byoc_discount_idr'];
$merchant['rating'] = (float)$merchant['rating'];

$bagStmt = $conn->prepare("SELECT * FROM rescue_bags WHERE merchant_id = ? ORDER BY id DESC");
$bagStmt->bind_param("i", $merchantId);
$bagStmt->execute();
$bagRes = $bagStmt->get_result();
$bags = [];
while ($b = $bagRes->fetch_assoc()) {
    $bags[] = [
        'id' => (int)$b['id'],
        'merchant_id' => (int)$b['merchant_id'],
        'bag_name' => $b['bag_name'],
        'description' => $b['description'],
        'original_value_idr' => (int)$b['original_value_idr'],
        'rescue_price_idr' => (int)$b['rescue_price_idr'],
        'weight_kg' => (float)$b['weight_kg'],
        'quota_available' => (int)$b['quota_available'],
        'production_time' => $b['production_time'],
        'consume_before' => $b['consume_before'],
        'pickup_window' => $b['pickup_window'],
        'allergens' => $b['allergens'],
        'hygiene_verified' => (int)$b['hygiene_verified'],
        'bag_image_url' => $b['bag_image_url']
    ];
}

$resSql = "SELECT r.*, u.name AS customer_name, u.phone AS customer_phone, rb.bag_name, rb.pickup_window
           FROM reservations r
           INNER JOIN users u ON r.user_id = u.id
           INNER JOIN rescue_bags rb ON r.bag_id = rb.id
           WHERE r.merchant_id = ?
           ORDER BY FIELD(r.status, 'RESERVED', 'COMPLETED', 'CANCELLED'), r.id DESC";
$rStmt = $conn->prepare($resSql);
$rStmt->bind_param("i", $merchantId);
$rStmt->execute();
$rRes = $rStmt->get_result();

$reservations = [];
$revenueRecovered = 0;
$kgRescued = 0.0;
$pendingCount = 0;
$completedCount = 0;

while ($r = $rRes->fetch_assoc()) {
    if ($r['status'] === 'COMPLETED') {
        $revenueRecovered += (int)$r['total_paid_idr'];
        $kgRescued += (float)$r['food_saved_kg'];
        $completedCount++;
    } elseif ($r['status'] === 'RESERVED') {
        $pendingCount++;
    }

    $reservations[] = [
        'id' => (int)$r['id'],
        'pickup_code' => $r['pickup_code'],
        'user_id' => (int)$r['user_id'],
        'merchant_id' => (int)$r['merchant_id'],
        'bag_id' => (int)$r['bag_id'],
        'quantity' => (int)$r['quantity'],
        'payment_method' => $r['payment_method'],
        'pickup_eta' => $r['pickup_eta'],
        'use_own_container' => (int)$r['use_own_container'],
        'allergy_note' => $r['allergy_note'],
        'total_paid_idr' => (int)$r['total_paid_idr'],
        'money_saved_idr' => (int)$r['money_saved_idr'],
        'food_saved_kg' => (float)$r['food_saved_kg'],
        'status' => $r['status'],
        'created_at' => $r['created_at'],
        'customer_name' => $r['customer_name'],
        'customer_phone' => $r['customer_phone'],
        'bag_name' => $r['bag_name'],
        'pickup_window' => $r['pickup_window']
    ];
}

echo json_encode([
    'result' => 'SUCCESS',
    'message' => 'Dashboard mitra berhasil dimuat',
    'merchant' => $merchant,
    'summary' => [
        'revenue_recovered_idr' => $revenueRecovered,
        'kg_rescued' => $kgRescued,
        'pending_count' => $pendingCount,
        'completed_count' => $completedCount
    ],
    'rescue_bags' => $bags,
    'reservations' => $reservations
]);
