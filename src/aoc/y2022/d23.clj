(ns aoc.y2022.d23
  (:require
    [clojure.set :as set]
    [clojure.string :as str]
    [dom-top.core :refer [loopr]]))

(defn parse-input [input]
  (let [rows (str/split-lines input)]
    (loopr [elves #{}]
           [row-idx (range (count rows))
            col-idx (range (count (nth rows row-idx)))]
           (recur
             (let [pos [row-idx col-idx]
                   c (get-in rows pos)]
               (if (= c \#)
                 (conj elves pos)
                 elves))))))

(defn neighbor-locations* [[row col :as elf]]
  (loopr [neighbors #{}]
         [r (range (dec row) (+ 2 row))
          c (range (dec col) (+ 2 col))]
         (recur
           (let [neighbor [r c]]
             (if (not= neighbor elf)
               (conj neighbors neighbor)
               neighbors)))))

(def neighbor-locations (memoize neighbor-locations*))

(defn neighbors [elves elf]
  (set/intersection elves (neighbor-locations elf)))

(defn n [elf]
  (-> elf
      (update 0 dec)))

(defn ne [elf]
  (-> elf
      (update 0 dec)
      (update 1 inc)))

(defn e [elf]
  (-> elf
      (update 1 inc)))

(defn se [elf]
  (-> elf
      (update 0 inc)
      (update 1 inc)))

(defn s [elf]
  (-> elf
      (update 0 inc)))

(defn sw [elf]
  (-> elf
      (update 0 inc)
      (update 1 dec)))

(defn w [elf]
  (-> elf
      (update 1 dec)))

(defn nw [elf]
  (-> elf
      (update 0 dec)
      (update 1 dec)))

(defn direction-neighbors* [dirs elf]
  (into #{}
        (map #(% elf))
        dirs))

(def memo-direction-neighbors* (memoize direction-neighbors*))

(defn direction-neighbors [& [primary & _ :as dirs]]
  (fn [elves elf]
    (let [ns (memo-direction-neighbors* dirs elf)]
      (when-not (seq (set/intersection elves ns))
        (primary elf)))))

(def north (direction-neighbors n ne nw))
(def south (direction-neighbors s se sw))
(def west (direction-neighbors w nw sw))
(def east (direction-neighbors e ne se))

(defn step [elves dirs elf]
  (let [nbrs (neighbors elves elf)]
    (when (seq nbrs)
      (some #(% nbrs elf) dirs))))

(defn step-all [elves dirs]
  (let [[proposals conflicts] (loopr [proposals {}
                                      conflicts #{}]
                                     [elf elves]
                                (if-let [prop (step elves dirs elf)]
                                  (if (contains? proposals prop)
                                    (recur proposals
                                           (conj conflicts prop))
                                    (recur (assoc proposals prop elf)
                                           conflicts))
                                  (recur proposals conflicts)))]
    (reduce-kv (fn [elves to from]
                 (if (contains? conflicts to)
                   elves
                   (-> elves (disj from) (conj to))))
               elves
               proposals)))

(def minmax (juxt (partial apply min) (partial apply max)))

(defn render [elves]
  (let [[min-row max-row] (minmax (map first elves))
        [min-col max-col] (minmax (map peek elves))]
    (doseq [r (range min-row (inc max-row))]
      (doseq [c (range min-col (inc max-col))]
        (if (contains? elves [r c])
          (print \#)
          (print \.)))
      (println)))
  (println))

(defn empty-space [elves]
  (let [[min-row max-row] (minmax (map first elves))
        [min-col max-col] (minmax (map peek elves))
        height (inc (- max-row min-row))
        width (inc (- max-col min-col))]
    (- (* height width) (count elves))))

(defn part-1 [input]
  (let [elves (parse-input input)
        dirs [north south west east]]
    (->> {:elves elves :dirs (cycle dirs)}
         (iterate (fn [{:keys [elves dirs]}]
                    {:elves (step-all elves (take 4 dirs))
                     :dirs (next dirs)}))
         (drop 10)
         first
         :elves
         empty-space)))

(defn part-2 [input]
  (let [elves (parse-input input)
        dirs [north south west east]]
    (->> {:elves elves :dirs (cycle dirs)}
         (iterate (fn [{:keys [elves dirs]}]
                    {:elves (step-all elves (take 4 dirs))
                     :dirs (next dirs)}))
         (partition 2 1)
         (take-while (fn [[{previous :elves} {current :elves}]]
                       (not= previous current)))
         count
         inc)))
