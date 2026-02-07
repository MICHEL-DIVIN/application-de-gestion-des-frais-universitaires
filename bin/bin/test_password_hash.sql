-- Script de test pour vérifier le hachage des mots de passe

-- Afficher les utilisateurs et leurs mots de passe
.headers on
.mode column
.width 15 20 25 40 15
SELECT id, username, email, SUBSTR(password, 1, 50) AS password_hash_preview, role 
FROM users;

-- Info
.print 
.print "Note: Les mots de passe sont maintenant hachés avec salt SHA-256"
.print "Les hash commencent par des caractères Base64 codés"
