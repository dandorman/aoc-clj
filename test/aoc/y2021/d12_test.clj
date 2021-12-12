(ns aoc.y2021.d12-test
  (:require [aoc.y2021.d12 :refer [part-1 part-2]]
            [aocd.core :as data]
            [clojure.test :refer [are deftest]]))

(def example-1
  "start-A
start-b
A-c
A-b
b-d
A-end
b-end")

(def example-2
  "dc-end
HN-start
start-kj
dc-start
dc-HN
LN-dc
HN-end
kj-sa
kj-HN
kj-dc")

(def example-3
  "fs-end
he-DX
fs-he
start-DX
pj-DX
end-zg
zg-sl
zg-pj
pj-he
RW-he
fs-DX
pj-RW
zg-RW
start-pj
he-WI
zg-he
pj-fs
start-RW")

(def input (data/input 2021 12))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    10 example-1
    19 example-2
    226 example-3
    4338 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    36 example-1
    103 example-2
    3509 example-3
    114189 input))
