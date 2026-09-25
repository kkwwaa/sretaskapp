package com.basova.sretaskapp.common.exception

import com.basova.sretaskapp.common.categoryNotFound

class CategoryNotFoundException(id: Long) : RuntimeException(categoryNotFound(id))