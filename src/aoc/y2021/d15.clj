(ns aoc.y2021.d15
  (:require [clojure.string :as str]
            [net.cgrand.xforms :as x]))

(defn parse-input [input]
  (into []
        (map (fn [x] (x/into [] (map #(- (int %) 48)) x)))
        (str/split-lines input)))

(defn neighbors [grid [row col]]
  (filter (partial get-in grid) [[(dec row) col]
                                 [(inc row) col]
                                 [row (dec col)]
                                 [row (inc col)]]))

(defn path [came-from current]
  (->> current
       (iterate came-from)
       (take-while identity)
       (reverse)))

(defn a*
  ([grid]
   (let [grid-height (count grid)
         grid-width (count (first grid))
         h (fn [[row col]] (+ (dec (- grid-height row)) (dec (- grid-width col))))]
     (a* grid
         [(dec grid-height) (dec grid-width)]
         {}
         {}
         {[0 0] 0}
         h
         [[0 0]])))
  ([grid goal came-from f g h fringe]
   (if (seq fringe)
     (let [current (first fringe)]
       (if (= goal current)
         (path came-from current)
         (let [nbr->cost (->> (neighbors grid current)
                              (into {}
                                    (comp
                                      (map (fn [nbr] [nbr (+ (g current) (get-in grid nbr))]))
                                      (filter (fn [[nbr cost]] (< cost (get g nbr ##Inf)))))))
               g (reduce-kv (fn [g nbr cost] (assoc g nbr cost)) g nbr->cost)
               nbrs (keys nbr->cost)
               f (reduce (fn [f nbr] (assoc f nbr (+ (g nbr) (h nbr)))) f nbrs)
               came-from (reduce #(assoc %1 %2 current) came-from nbrs)
               fringe (->> (concat (rest fringe) nbrs)
                           (sort-by f))]
           (recur grid goal came-from f g h fringe))))
     (throw (ex-info "no valid path" {})))))

(defn part-1 [input]
  (let [grid (parse-input input)
        path (a* grid)]
    (transduce
      (map (partial get-in grid))
      +
      (rest path))))

(defn enlarge [grid]
  (let [changes (flatten (for [x (range 5)]
                           (range x (+ x 5))))
        grids (map (fn [n]
                     (mapv (fn [row]
                             (mapv (fn [col]
                                     (let [val (+ col n)]
                                       (if (< 9 val)
                                         (- val 9)
                                         val)))
                                   row))
                           grid))
                   changes)
        grids (partition 5 grids)]
    (reduce (fn [ubergrid grid-row]
              (into ubergrid (apply mapv (comp vec concat) grid-row)))
            []
            grids)))

(defn part-2 [input]
  (let [grid (enlarge (parse-input input))
        path (a* grid)]
    (transduce
      (map (partial get-in grid))
      +
      (rest path))))