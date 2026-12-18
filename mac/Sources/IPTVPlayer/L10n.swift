import Foundation

/// Перевод строки: ключ — русский текст, английский вариант лежит в en.lproj/Localizable.strings.
func tr(_ s: String) -> String { NSLocalizedString(s, comment: "") }
