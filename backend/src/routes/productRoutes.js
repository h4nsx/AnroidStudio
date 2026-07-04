const express = require('express');
const router = express.Router();
const productController = require('../controllers/productController');

router.get('/', productController.getProducts);
router.get('/:id', productController.getProductDetail);
router.post('/:id/rate', productController.rateProduct);

module.exports = router;
