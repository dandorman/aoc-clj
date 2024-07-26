(ns aoc.y2019.d10
  (:require
    [aoc.util :as u]
    [clojure.string :as str]))

(defn min-row [asteroids]
  (->> asteroids (map first) (apply min)))

(defn max-row [asteroids]
  (->> asteroids (map first) (apply max)))

(defn min-col [asteroids]
  (->> asteroids (map second) (apply min)))

(defn max-col [asteroids]
  (->> asteroids (map second) (apply max)))

(defn parse-input [input]
  (let [grid (str/split-lines input)
        asteroids (reduce (fn [asteroids row]
                            (reduce (fn [asteroids col]
                                      (cond-> asteroids
                                              (= \# (get-in grid [row col]))
                                              (conj [row col])))
                                    asteroids
                                    (-> grid (nth row) count range)))
                          #{}
                          (-> grid count range))]
    (with-meta asteroids {:min-row (min-row asteroids)
                          :max-row (max-row asteroids)
                          :min-col (min-col asteroids)
                          :max-col (max-col asteroids)})))

(defn slopes [rises runs]
  (sort-by
    #(apply / %)
    (->> (for [rise rises
               run runs
               :let [divisor (u/gcd rise run)]]
           [(quot rise divisor) (quot run divisor)])
         (into #{})
         (into []))))

(defn all-slopes [asteroids [row col]]
  (let [{:keys [max-row max-col]} (meta asteroids)]
    (into
      []
      (concat
        [[-1 0]]
        (slopes (range -1 (- (inc row)) -1)
                (range 1 (inc (- max-col col))))
        [[0 1]]
        (slopes (range 1 (inc (- max-row row)))
                (range 1 (inc (- max-col col))))
        [[1 0]]
        (slopes (range 1 (inc (- max-row row)))
                (range -1 (- (inc col)) -1))
        [[0 -1]]
        (slopes (range -1 (- (inc row)) -1)
                (range -1 (- (inc col)) -1))))))

(defn in-bounds? [asteroids [row col]]
  (let [{:keys [min-row max-row min-col max-col]} (meta asteroids)]
    (and (<= min-row row max-row)
         (<= min-col col max-col))))

(defn next-point [location [rise run]]
  (-> location
      (update 0 + rise)
      (update 1 + run)))

(defn visible-asteroids [asteroids asteroid]
  (let [lines (all-slopes asteroids asteroid)]
    (loop [visible #{}
           slope->location (zipmap lines (repeat asteroid))]
      (if (empty? slope->location)
        visible
        (let [[slope location] (first slope->location)
              location (next-point location slope)]
          (cond
            (contains? asteroids location)
            (recur (conj visible location)
                   (dissoc slope->location slope))

            (not (in-bounds? asteroids location))
            (recur visible
                   (dissoc slope->location slope))

            :else
            (recur visible
                   (assoc slope->location slope location))))))))

(defn visible->asteroid [asteroids]
  (reduce (fn [v->a asteroid]
            (assoc v->a (count (visible-asteroids asteroids asteroid)) asteroid))
          {}
          asteroids))

(defn part-1 [input]
  (->> input
       parse-input
       visible->asteroid
       keys
       (apply max)))

(defn vaporize [asteroids lasers]
  (when-let [{:keys [slope location] :as laser} (first lasers)]
    (let [target (next-point location slope)]
      (cond
        (contains? asteroids target)
        [target (conj (subvec lasers 1) (assoc laser :location target))]

        (not (in-bounds? asteroids target))
        (recur asteroids (subvec lasers 1))

        :else
        (recur asteroids (assoc-in lasers [0 :location] target))))))

(defn vaporized [asteroids lasers]
  (lazy-seq
    (when-not (or (empty? asteroids) (empty? lasers))
      (when-let [[asteroid lasers'] (vaporize asteroids lasers)]
        (cons asteroid (vaporized (disj asteroids asteroid) lasers'))))))

(defn part-2 [input]
  (let [asteroids (parse-input input)
        v->a (visible->asteroid asteroids)
        most-asteroids (->> v->a keys (apply max))
        station (get v->a most-asteroids)
        lines (all-slopes asteroids station)
        lasers (mapv (fn [x] {:slope x :location station}) lines)
        [row col] (->> (vaporized asteroids lasers)
                       (drop 199)
                       (first))]
    (+ (* col 100) row)))
