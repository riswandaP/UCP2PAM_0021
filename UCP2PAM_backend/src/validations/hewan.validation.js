const { body } = require('express-validator');

const hewanRules = [
  body('nama').trim().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').trim().notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga')
    .isInt({ gt: 0 }).withMessage('Harga harus berupa angka bulat lebih dari 0')
    .toInt(),
  body('tanggal_lahir')
    .optional({ values: 'falsy' })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual'])
    .withMessage("Status harus 'tersedia' atau 'terjual'"),
];

exports.createHewan = hewanRules;
exports.updateHewan = hewanRules;
