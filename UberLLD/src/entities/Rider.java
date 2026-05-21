package entities;

import java.util.Objects;

/**
 * Rider is immutable because rider identity and contact fields do not change during ride allocation.
 * Keeping identity objects immutable makes repository reads safe without defensive copies.
 */
public class Rider {
	private final String id;
	private final String name;
	private final String phone;
	
	public Rider(String id, String name, String phone) {
		this.id = Objects.requireNonNull(id);
		this.name = Objects.requireNonNull(name);
		this.phone = Objects.requireNonNull(phone);
	}
	
	public String getId() {
		return id;
	}
	
	public String getName() {
		return name;
	}
	
	public String getPhone() {
		return phone;
	}

}
