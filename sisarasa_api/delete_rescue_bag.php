<?php
require_once __DIR__ . '/config.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse('ERROR', 'Method harus POST');
}

$merchantId = (int)($_POST['merchant_id'] ?? 0);
$bagId = (int)($_POST['bag_id'] ?? 0);

if ($merchantId <= 0 || $bagId <= 0) {
    sendResponse('ERROR', 'merchant_id dan bag_id wajib diisi');
}

$stmt = $conn->prepare("SELECT COUNT(*) AS total_active FROM reservations WHERE bag_id = ? AND status = 'RESERVED'");
$stmt->bind_param("i", $bagId);
$stmt->execute();
$row = $stmt->get_result()->fetch_assoc();

if ((int)$row['total_active'] > 0) {
    sendResponse('ERROR', 'Paket tidak dapat dihapus karena masih ada tiket pickup yang aktif.');
}

$del = $conn->prepare("DELETE FROM rescue_bags WHERE id = ? AND merchant_id = ?");
$del->bind_param("ii", $bagId, $merchantId);
if (!$del->execute()) {
    sendResponse('ERROR', 'Gagal menghapus Rescue Bag');
}

sendResponse('SUCCESS', 'Paket Rescue Bag berhasil dihapus');
