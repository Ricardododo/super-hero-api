const API_BASE = '/api';
    let currentToken = localStorage.getItem('token');
    let currentUser = JSON.parse(localStorage.getItem('user') || 'null');
    let currentOffset = 0;
    const LIMIT = 20;
    let currentCharacterId = null;

    // ========== UTILIDADES ==========
    function updateUI() {
        if (currentToken && currentUser) {
            document.getElementById('authSection').querySelectorAll('.auth-form:not(#userInfo)').forEach(el => el.style.display = 'none');
            document.getElementById('userInfo').style.display = 'flex';
            document.getElementById('userNameDisplay').textContent = currentUser.fullName || currentUser.email;
            document.getElementById('searchSection').style.display = 'flex';
        } else {
            document.getElementById('authSection').querySelectorAll('.auth-form:not(#userInfo)').forEach(el => el.style.display = 'flex');
            document.getElementById('userInfo').style.display = 'none';
            document.getElementById('searchSection').style.display = 'none';
            document.getElementById('charactersGrid').innerHTML = '';
            document.getElementById('paginationControls').innerHTML = '';
            currentOffset = 0;
        }
    }

    async function fetchWithAuth(url, options = {}) {
        const headers = {
            'Content-Type': 'application/json',
            ...(currentToken && { 'Authorization': `Bearer ${currentToken}` }),
            ...options.headers
        };
        const response = await fetch(url, { ...options, headers });
        if (response.status === 401) {
            localStorage.removeItem('token');
            localStorage.removeItem('user');
            currentToken = null;
            currentUser = null;
            updateUI();
            alert('Sesión expirada. Inicia sesión de nuevo.');
            throw new Error('Unauthorized');
        }
        return response;
    }

    function showMessage(elementId, text, type) {
        const el = document.getElementById(elementId);
        el.textContent = text;
        el.className = 'message ' + (type || 'success');
        setTimeout(() => { el.className = 'message'; el.textContent = ''; }, 5000);
    }

    // ========== REGISTRO ==========
    document.getElementById('registerBtn').addEventListener('click', async () => {
        const email = document.getElementById('registerEmail').value;
        const password = document.getElementById('registerPassword').value;
        const fullName = document.getElementById('registerFullName').value;
        try {
            const resp = await fetch(API_BASE + '/auth/register', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ email, password, fullName })
            });
            const data = await resp.text();
            if (resp.ok) {
                showMessage('registerMessage', '✅ Registro exitoso. Inicia sesión.', 'success');
                document.getElementById('registerEmail').value = '';
                document.getElementById('registerPassword').value = '';
                document.getElementById('registerFullName').value = '';
            } else {
                showMessage('registerMessage', '❌ ' + data, 'error');
            }
        } catch (e) {
            showMessage('registerMessage', '❌ Error al registrar', 'error');
        }
    });

    // ========== LOGIN ==========
    document.getElementById('loginBtn').addEventListener('click', async () => {
        const email = document.getElementById('loginEmail').value;
        const password = document.getElementById('loginPassword').value;
        try {
            const resp = await fetch(API_BASE + '/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ email, password })
            });
            const data = await resp.json();
            if (resp.ok) {
                currentToken = data.token;
                currentUser = { email: data.email, fullName: data.fullName, role: data.role };
                localStorage.setItem('token', currentToken);
                localStorage.setItem('user', JSON.stringify(currentUser));
                updateUI();
                showMessage('loginMessage', '✅ Bienvenido ' + (currentUser.fullName || currentUser.email), 'success');
                document.getElementById('loginEmail').value = '';
                document.getElementById('loginPassword').value = '';
                searchCharacters();
            } else {
                showMessage('loginMessage', '❌ ' + (data.message || 'Error al iniciar sesión'), 'error');
            }
        } catch (e) {
            showMessage('loginMessage', '❌ Error al iniciar sesión', 'error');
        }
    });

    // ========== LOGOUT ==========
    document.getElementById('logoutBtn').addEventListener('click', () => {
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        currentToken = null;
        currentUser = null;
        updateUI();
        document.getElementById('charactersGrid').innerHTML = '';
        document.getElementById('paginationControls').innerHTML = '';
    });

    // ========== BÚSQUEDA DE PERSONAJES ==========
    async function searchCharacters(name, offset) {
        const grid = document.getElementById('charactersGrid');
        grid.innerHTML = '<p>Cargando...</p>';
        const searchTerm = name || document.getElementById('searchInput').value.trim() || 'Batman';
        const url = API_BASE + '/characters?name=' + encodeURIComponent(searchTerm) + '&limit=' + LIMIT + '&offset=' + (offset || 0);
        try {
            const resp = await fetchWithAuth(url);
            if (!resp.ok) throw new Error(await resp.text() || 'Error al buscar');
            const data = await resp.json();
            if (data.status_code === 1) {
                renderCharacters(data.results || [], data);
                renderPagination(data, searchTerm);
            } else {
                grid.innerHTML = '<p>Error: ' + (data.error || 'Sin resultados') + '</p>';
            }
        } catch (e) {
            grid.innerHTML = '<p>❌ Error: ' + e.message + '</p>';
        }
    }

    function renderCharacters(characters, fullData) {
        const grid = document.getElementById('charactersGrid');
        if (!characters || characters.length === 0) {
            grid.innerHTML = '<p>No se encontraron personajes.</p>';
            return;
        }
        grid.innerHTML = '';
        characters.forEach(character => {
            let imageUrl = 'https://via.placeholder.com/250x250/0f3460/ffffff?text=Sin+imagen';
            if (character.image) {
                if (typeof character.image === 'object' && character.image.medium_url) {
                    imageUrl = character.image.medium_url;
                } else if (typeof character.image === 'string') {
                    imageUrl = character.image;
                }
            }
            if (imageUrl.startsWith('//')) imageUrl = 'https:' + imageUrl;
            if (imageUrl.startsWith('http')) imageUrl = imageUrl.replace('http://', 'https://');

            const card = document.createElement('div');
            card.className = 'character-card';
            card.innerHTML = `
                <img src="${imageUrl}" alt="${character.name}" loading="lazy">
                <div class="info">
                    <h3>${character.name}</h3>
                    <p>${character.deck || 'Sin descripción'}</p>
                </div>
            `;
            card.addEventListener('click', () => showDetail(character));
            grid.appendChild(card);
        });
    }

    function renderPagination(data, searchTerm) {
        const container = document.getElementById('paginationControls');
        container.innerHTML = '';
        const total = data.number_of_total_results || 0;
        const currentOffset = data.offset || 0;
        const limit = data.limit || LIMIT;
        if (total === 0) return;

        const prev = document.createElement('button');
        prev.textContent = '◀ Anterior';
        prev.disabled = currentOffset === 0;
        prev.addEventListener('click', () => {
            const newOffset = Math.max(0, currentOffset - limit);
            searchCharacters(searchTerm, newOffset);
        });
        container.appendChild(prev);

        const info = document.createElement('span');
        info.textContent = `Mostrando ${currentOffset+1} - ${Math.min(currentOffset+limit, total)} de ${total}`;
        container.appendChild(info);

        const next = document.createElement('button');
        next.textContent = 'Siguiente ▶';
        next.disabled = currentOffset + limit >= total;
        next.addEventListener('click', () => {
            const newOffset = currentOffset + limit;
            searchCharacters(searchTerm, newOffset);
        });
        container.appendChild(next);
    }

    // ========== DETALLE Y FAVORITOS ==========
    async function showDetail(character) {
        if (!character || !character.id) {
                console.error('❌ Personaje sin ID:', character);
                alert('Error: El personaje no tiene ID válido');
                return;
            }
        currentCharacterId = character.id;
        console.log('🔍 Mostrando detalle de:', character.name, 'ID:', character.id);
        const modal = document.getElementById('detailModal');
        document.getElementById('detailName').textContent = character.name || 'Sin nombre';
        document.getElementById('detailRealName').textContent = character.real_name || 'Desconocido';
        document.getElementById('detailDescription').textContent = character.deck || character.description || 'Sin descripción';
        const publisherName = (character.publishers && character.publishers.length > 0) ?
            character.publishers.map(p => p.name).join(', ') : 'No especificado';
        document.getElementById('detailPublisher').textContent = publisherName;
        document.getElementById('detailIssueCount').textContent = character.issue_count || 'N/A';
        document.getElementById('detailLink').href = character.site_detail_url || '#';

        let imageUrl = 'https://via.placeholder.com/600x400/0f3460/ffffff?text=Sin+imagen';
        if (character.image) {
            if (typeof character.image === 'object' && character.image.super_url) {
                imageUrl = character.image.super_url;
            } else if (typeof character.image === 'object' && character.image.medium_url) {
                imageUrl = character.image.medium_url;
            } else if (typeof character.image === 'string') {
                imageUrl = character.image;
            }
        }
        if (imageUrl.startsWith('//')) imageUrl = 'https:' + imageUrl;
        if (imageUrl.startsWith('http')) imageUrl = imageUrl.replace('http://', 'https://');
        document.getElementById('detailImage').src = imageUrl;

        // Verificar si está en favoritos
        try {
            const resp = await fetchWithAuth(API_BASE + '/favorites');
            if (resp.ok) {
                const favs = await resp.json();
                const isFavorite = favs.some(f => String(f.marvelCharacterId) === String(character.id));
                const btn = document.getElementById('favoriteToggleBtn');
                btn.textContent = isFavorite ? '⭐ Quitar de favoritos' : '⭐ Añadir a favoritos';
                btn.onclick = () => toggleFavorite(character.id, character.name);
            }
        } catch (e) {
            console.warn('Error al verificar favorito:', e);
        }

        modal.classList.add('active');
    }

    document.getElementById('closeModal').addEventListener('click', () => {
        document.getElementById('detailModal').classList.remove('active');
    });
    document.getElementById('detailModal').addEventListener('click', (e) => {
        if (e.target === e.currentTarget) {
            document.getElementById('detailModal').classList.remove('active');
        }
    });

    // ========== TOGGLE FAVORITO ==========
    async function toggleFavorite(characterId, characterName) {
        if (!characterId) {
                console.error('❌ ID de personaje inválido:', characterId);
                alert('Error: ID de personaje inválido');
                return;
            }
        try {
            const url = `${API_BASE}/favorites/${characterId}?name=${encodeURIComponent(characterName || '')}`;
            const resp = await fetchWithAuth(url, { method: 'POST' });
            const text = await resp.text();
            alert(text);
            // Actualizar botón en el modal
            const favResp = await fetchWithAuth(`${API_BASE}/favorites`);
            const favData = await favResp.json();
            const isFavorite = favData.some(f => String(f.marvelCharacterId) === String(characterId));
            const btn = document.getElementById('favoriteToggleBtn');
            if (btn) {
                btn.textContent = isFavorite ? '⭐ Quitar de favoritos' : '⭐ Añadir a favoritos';
            }
        } catch (e) {
            alert('Error: ' + e.message);
        }
    }

    // ========== CARGAR FAVORITOS ==========
    async function loadFavorites() {
        const grid = document.getElementById('charactersGrid');
        grid.innerHTML = '<p>Cargando favoritos...</p>';
        try {
            const resp = await fetchWithAuth(API_BASE + '/favorites');
            if (!resp.ok) throw new Error('Error al cargar favoritos');
            const data = await resp.json();
            if (data.length === 0) {
                grid.innerHTML = '<p>No tienes personajes favoritos.</p>';
                return;
            }
            const characters = [];
            for (const fav of data) {
                if (!fav.marvelCharacterId || fav.marvelCharacterId === 'null' || fav.marvelCharacterId === 'undefined') {
                        console.warn('⚠️ Favorito con ID inválido:', fav);
                        continue; // Saltar este favorito
                    }
                    try {
                        const resp2 = await fetchWithAuth(`${API_BASE}/characters/${fav.marvelCharacterId}`);
                        if (resp2.ok) {
                            const charData = await resp2.json();
                            if (charData.status_code === 1 && charData.results) {
                                characters.push(charData.results);
                            } else {
                                console.warn('Personaje no encontrado en Comic Vine:', fav.marvelCharacterId);
                            }
                        } else {
                            console.warn('Error al obtener personaje:', fav.marvelCharacterId, resp2.status);
                        }
                    } catch (e) {
                        console.warn('Error obteniendo detalle de favorito:', e);
                    }
                }
                if (characters.length === 0) {
                    grid.innerHTML = '<p>No se pudieron cargar los personajes favoritos (algunos pueden no existir en Comic Vine).</p>';
                } else {
                    renderCharacters(characters, { number_of_total_results: characters.length, offset: 0, limit: characters.length });
                    document.getElementById('paginationControls').innerHTML = '';
                }
            } catch (e) {
                grid.innerHTML = '<p>❌ Error: ' + e.message + '</p>';
            }
        }

    // ========== CARGAR HISTORIAL ==========
    async function loadHistory() {
        const grid = document.getElementById('charactersGrid');
        grid.innerHTML = '<p>Cargando historial...</p>';
        try {
            const resp = await fetchWithAuth(API_BASE + '/history');
            if (!resp.ok) throw new Error('Error al cargar historial');
            const data = await resp.json();
            if (data.length === 0) {
                grid.innerHTML = '<p>No hay historial de búsquedas.</p>';
                return;
            }
            let html = '<h3>Últimas búsquedas</h3><ul style="list-style:none; padding:0;">';
            data.forEach(item => {
                const date = new Date(item.searchDate);
                const formattedDate = isNaN(date) ? 'Fecha inválida' : date.toLocaleString();
                html += `<li style="padding:8px; border-bottom:1px solid #333;"><strong>${item.searchTerm}</strong> - ${formattedDate}</li>`;
            });
            html += '</ul>';
            grid.innerHTML = html;
            document.getElementById('paginationControls').innerHTML = '';
        } catch (e) {
            grid.innerHTML = '<p>❌ Error: ' + e.message + '</p>';
        }
    }

    // ========== EVENTOS DE BÚSQUEDA ==========
    document.getElementById('searchBtn').addEventListener('click', () => {
        currentOffset = 0;
        searchCharacters();
    });
    document.getElementById('searchInput').addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            currentOffset = 0;
            searchCharacters();
        }
    });

    // ========== EVENTOS DE FAVORITOS E HISTORIAL ==========
    // Ahora registramos los listeners después de que las funciones estén definidas
    document.getElementById('favoritesBtn').addEventListener('click', loadFavorites);
    document.getElementById('historyBtn').addEventListener('click', loadHistory);

    // ========== INICIALIZACIÓN ==========
    updateUI();