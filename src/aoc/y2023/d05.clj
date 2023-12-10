(ns aoc.y2023.d05
  (:require
    [clojure.edn :as edn]
    [clojure.string :as str]))

(defn parse-input [input]
  (let [[seeds _ & lines] (str/split-lines input)
        [_ seeds] (re-matches #"seeds:\s+(.+)" seeds)
        seeds (edn/read-string (format "[%s]" seeds))
        mappings (->> lines
                      (partition-by empty?)
                      (partition 1 2)
                      (mapcat identity)
                      (map (partial drop 1))
                      (map (partial map #(edn/read-string (format "[%s]" %)))))]
    {:seeds seeds :mappings mappings}))

(defn find-mapping [n [dest src length]]
  (when (<= src n (+ src (dec length)))
    (+ dest (- n src))))

(defn mapping* [m n]
  (if-let [n' (some (partial find-mapping n) m)]
    n'
    n))

(defn seed->location [mappings seed]
  (reduce (fn [n mapping]
            (mapping* mapping n))
          seed
          mappings))

(defn part-1 [input]
  (let [{:keys [seeds mappings]} (parse-input input)
        locations (map (partial seed->location mappings) seeds)]
    (apply min locations)))

;;
;; part 2
;;

(defn normalize-mappings [high-num mappings]
  (loop [normalized []
         [[out _ length :as mapping] :as mappings] (sort mappings)
         num 0]
    (if (seq mappings)
      (if (< num out)
        (recur (conj normalized [num num (- out num)] mapping)
               (next mappings)
               (+ out length))
        (recur (conj normalized mapping)
               (next mappings)
               (+ out length)))
      (if (< num high-num)
        (conj normalized [num num (- high-num num)])
        normalized))))
(defn overlap [[in-dst in-src in-length] [out-dst out-src out-length]]
  (let [[in-start in-end] [in-src (+ in-src in-length)]
        [out-start out-end] [out-dst (+ out-dst out-length)]]
    (when (or (and (<= in-start out-start)
                   (< out-start in-end)
                   (<= in-end out-end))
              (and (<= out-start in-start)
                   (< in-start out-end)
                   (<= out-end in-end))
              (and (<= in-start out-start)
                   (<= out-end in-end))
              (and (<= out-start in-start)
                   (<= in-end out-end)))
      (let [start (max in-start out-start)
            end (min in-end out-end)
            length (- end start)]
        [start (+ start (- out-src out-dst)) length]))))

(defn dig [mappings location]
  (if (seq mappings)
    (some (fn [mapping]
            (when-let [o (overlap location mapping)]
              (dig (next mappings) o)))
          (first mappings))
    (nth location 1)))

(defn part-2 [input]
  (let [{:keys [seeds mappings]} (parse-input input)
        mappings' mappings
        mappings (->> mappings
                      (map (comp vec sort))
                      reverse
                      vec)
        seed-ranges (mapv (fn [[in range]] [in in range]) (partition 2 seeds))
        high-number (->> (concat mappings)
                         (mapcat identity)
                         (concat seed-ranges)
                         (mapcat (fn [[a b c]] [(+ a c) (+ b c)]))
                         (apply max))
        [locations & other-mappings] (mapv (partial normalize-mappings high-number) mappings)
        other-mappings (conj (vec other-mappings) seed-ranges)
        seed (some #(dig other-mappings %) locations)]
    (seed->location mappings' seed)))
