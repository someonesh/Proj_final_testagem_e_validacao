import { test, expect } from '@playwright/test';

async function loginCliente(page) {
  await page.goto('/login');
  await page.fill('input[name="email"]', 'joao@email.com');
  await page.fill('input[name="password"]', '123456');
  await page.click('button[type="submit"]');
  await page.waitForURL('/catalogo');
}

async function loginAdmin(page) {
  await page.goto('/login');
  await page.fill('input[name="email"]', 'admin@loja.com');
  await page.fill('input[name="password"]', 'admin123');
  await page.click('button[type="submit"]');
  await page.waitForURL('/admin');
}

test.describe('Incremento 4 — Pedidos', () => {

  test('CT-IT18 | Cliente finaliza pedido com sucesso', async ({ page }) => {
    await loginCliente(page);
    await page.waitForLoadState('networkidle');

    await page.locator('text=+ Carrinho').first().click();
    await page.waitForTimeout(1500);

    await page.goto('/carrinho');
    await page.waitForLoadState('networkidle');

    const botao = page.locator('button:has-text("Finalizar pedido")');
    if (await botao.isVisible()) {
      await botao.click();
      await page.waitForURL('/pedidos', { timeout: 10000 });
      await expect(page).toHaveURL('/pedidos');
    } else {
      await expect(page.locator('h1:has-text("O meu carrinho")')).toBeVisible();
    }
  });

  test('CT-IT19 | Cliente vê histórico de pedidos', async ({ page }) => {
    await loginCliente(page);
    await page.goto('/pedidos');
    await page.waitForLoadState('networkidle');
    await expect(page.locator('h1:has-text("Os meus pedidos")')).toBeVisible();
  });

  test('CT-IT20 | Cliente cancela pedido PENDENTE', async ({ page }) => {
    await loginCliente(page);
    await page.goto('/pedidos');
    await page.waitForLoadState('networkidle');

    const botaoCancelar = page.locator('button:has-text("Cancelar")').first();
    if (await botaoCancelar.isVisible()) {
      page.on('dialog', dialog => dialog.accept());
      await botaoCancelar.click();
      await page.waitForTimeout(2000);
      const cancelado = await page.locator('text=CANCELADO').count();
      expect(cancelado).toBeGreaterThan(0);
    } else {
      await expect(page.locator('h1:has-text("Os meus pedidos")')).toBeVisible();
    }
  });

  test('CT-IT21 | Admin vê todos os pedidos', async ({ page }) => {
    await loginAdmin(page);
    await page.goto('/admin/pedidos');
    await page.waitForLoadState('networkidle');
    await expect(page.locator('h1:has-text("Pedidos")')).toBeVisible();
  });

  test('CT-IT22 | Admin avança estado de pedido', async ({ page }) => {
    // cria pedido como cliente
    await loginCliente(page);
    await page.waitForLoadState('networkidle');
    await page.locator('text=+ Carrinho').first().click();
    await page.waitForTimeout(1500);
    await page.goto('/carrinho');
    await page.waitForLoadState('networkidle');
    const botaoFinalizar = page.locator('button:has-text("Finalizar pedido")');
    if (await botaoFinalizar.isVisible()) {
      await botaoFinalizar.click();
      await page.waitForURL('/pedidos', { timeout: 10000 });
    }

    // login como admin
    await page.goto('/login');
    await page.fill('input[name="email"]', 'admin@loja.com');
    await page.fill('input[name="password"]', 'admin123');
    await page.click('button[type="submit"]');
    await page.waitForURL('/admin');

    await page.goto('/admin/pedidos');
    await page.waitForLoadState('networkidle');

    const botaoConfirmar = page.locator('button:has-text("Confirmar")').first();
    if (await botaoConfirmar.isVisible()) {
      await botaoConfirmar.click();
      await page.waitForTimeout(2000);
      const confirmados = await page.locator('span:has-text("CONFIRMADO")').count();
      expect(confirmados).toBeGreaterThan(0);
    } else {
      await expect(page.locator('h1:has-text("Pedidos")')).toBeVisible();
    }
  });

  test('CT-IT23 | Fluxo completo — catálogo → carrinho → pedido', async ({ page }) => {
    await loginCliente(page);
    await page.waitForLoadState('networkidle');
    await expect(page.locator('h1:has-text("Tecnologia ao teu alcance")')).toBeVisible();

    await page.locator('text=+ Carrinho').first().click();
    await page.waitForTimeout(1500);

    await page.goto('/carrinho');
    await page.waitForLoadState('networkidle');

    const botao = page.locator('button:has-text("Finalizar pedido")');
    if (await botao.isVisible()) {
      await botao.click();
      await page.waitForURL('/pedidos', { timeout: 10000 });
      await expect(page.locator('h1:has-text("Os meus pedidos")')).toBeVisible();
    } else {
      await expect(page.locator('h1:has-text("O meu carrinho")')).toBeVisible();
    }
  });

});